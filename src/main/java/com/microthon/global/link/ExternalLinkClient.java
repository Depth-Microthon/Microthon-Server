package com.microthon.global.link;

import com.microthon.global.link.ExternalLinkException.Reason;
import jakarta.annotation.PreDestroy;
import java.io.IOException;
import java.io.InputStream;
import java.net.IDN;
import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;
import java.time.Duration;
import java.util.Arrays;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Pattern;
import org.apache.hc.client5.http.DnsResolver;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.ManagedHttpClientConnectionFactory;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.Header;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.HttpHeaders;
import org.apache.hc.core5.http.config.Http1Config;
import org.apache.hc.core5.util.Timeout;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/** 외부 링크 접속. 내부 주소를 막고 리다이렉트 3번, 5초, 5MB로 제한 */
@Component
class ExternalLinkClient {

  static final int MAX_BODY_BYTES = 5 * 1024 * 1024;

  private static final int MAX_REDIRECTS = 3;
  private static final Set<Integer> REDIRECT_STATUSES = Set.of(301, 302, 303, 307, 308);
  private static final Duration TIME_LIMIT = Duration.ofSeconds(5);
  private static final int MAX_CONNECTIONS = 50;
  private static final int MAX_CONNECTIONS_PER_HOST = 20;
  private static final int MAX_HEADER_COUNT = 100;
  private static final int MAX_LINE_LENGTH = 16 * 1024;

  private final ExternalAddressPolicy policy;
  private final Duration timeLimit;
  private final CloseableHttpClient httpClient;

  /** 전체 제한 시간을 지키기 위한 별도 실행 */
  private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();

  @Autowired
  ExternalLinkClient(ExternalAddressPolicy policy) {
    this(policy, TIME_LIMIT);
  }

  ExternalLinkClient(ExternalAddressPolicy policy, Duration timeLimit) {
    this.policy = policy;
    this.timeLimit = timeLimit;
    this.httpClient = createHttpClient(policy, Timeout.of(timeLimit));
  }

  /** 상태 코드만 확인 */
  int getStatus(String url) {
    return execute(url, (uri, response) -> response.getCode());
  }

  /** 본문까지 조회. 5MB를 넘으면 앞부분만 받음 */
  ExternalLinkResponse get(String url) {
    return execute(url, ExternalLinkClient::readBody);
  }

  @PreDestroy
  void close() throws IOException {
    executor.shutdownNow();
    httpClient.close();
  }

  private <T> T execute(String url, ResponseReader<T> reader) {
    AtomicReference<HttpGet> current = new AtomicReference<>();
    Future<T> result = executor.submit(() -> follow(url, current, reader));
    try {
      return result.get(timeLimit.toMillis(), TimeUnit.MILLISECONDS);
    } catch (TimeoutException e) {
      throw new ExternalLinkException(Reason.TIMEOUT, e);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new ExternalLinkException(Reason.FAILED, e);
    } catch (ExecutionException e) {
      throw e.getCause() instanceof ExternalLinkException cause
          ? cause
          : new ExternalLinkException(Reason.FAILED, e.getCause());
    } finally {
      // 시간이 넘었으면 접속 끊기
      result.cancel(true);
      HttpGet request = current.get();
      if (request != null) {
        request.cancel();
      }
    }
  }

  private <T> T follow(String url, AtomicReference<HttpGet> current, ResponseReader<T> reader)
      throws IOException {
    URI uri = parse(url);
    for (int redirects = 0; redirects <= MAX_REDIRECTS; redirects++) {
      policy.assertAllowed(uri);
      HttpGet request = new HttpGet(uri);
      current.set(request);
      if (Thread.currentThread().isInterrupted()) {
        throw new ExternalLinkException(Reason.TIMEOUT, "제한 시간이 지났습니다");
      }
      ClassicHttpResponse response = httpClient.executeOpen(null, request, null);
      try {
        Header location = response.getFirstHeader(HttpHeaders.LOCATION);
        if (location == null || !REDIRECT_STATUSES.contains(response.getCode())) {
          return reader.read(uri, response);
        }
        uri = parse(uri.resolve(encodeSpaces(location.getValue())).toString());
      } catch (IllegalArgumentException e) {
        throw new ExternalLinkException(Reason.FAILED, e);
      } finally {
        // 남은 본문을 받지 않도록 연결부터 끊음
        request.cancel();
        closeQuietly(response);
      }
    }
    throw new ExternalLinkException(Reason.FAILED, "리다이렉트가 너무 많습니다");
  }

  private static ExternalLinkResponse readBody(URI uri, ClassicHttpResponse response)
      throws IOException {
    HttpEntity entity = response.getEntity();
    byte[] body = new byte[0];
    if (entity != null) {
      InputStream content = entity.getContent();
      body = content.readNBytes(MAX_BODY_BYTES + 1);
    }
    boolean truncated = body.length > MAX_BODY_BYTES;
    return new ExternalLinkResponse(
        response.getCode(),
        uri.toString(),
        entity == null ? null : entity.getContentType(),
        truncated ? Arrays.copyOf(body, MAX_BODY_BYTES) : body,
        truncated);
  }

  /** 한글 도메인과 경로를 접속할 수 있는 형태로 변환 */
  static URI parse(String url) {
    try {
      URI uri = URI.create(url.strip());
      if (uri.getHost() == null && uri.getRawAuthority() != null) {
        uri =
            URI.create(
                url.strip()
                    .replaceFirst(
                        Pattern.quote(uri.getRawAuthority()), IDN.toASCII(uri.getAuthority())));
      }
      return URI.create(uri.toASCIIString());
    } catch (IllegalArgumentException e) {
      throw new ExternalLinkException(Reason.BLOCKED, e);
    }
  }

  private static String encodeSpaces(String location) {
    return location.strip().replace(" ", "%20");
  }

  private static void closeQuietly(ClassicHttpResponse response) {
    try {
      response.close();
    } catch (IOException e) {
      // 이미 끊은 연결이라 무시
    }
  }

  private static CloseableHttpClient createHttpClient(
      ExternalAddressPolicy policy, Timeout timeout) {
    return HttpClients.custom()
        .setConnectionManager(
            PoolingHttpClientConnectionManagerBuilder.create()
                .setDnsResolver(new PolicyDnsResolver(policy))
                .setMaxConnTotal(MAX_CONNECTIONS)
                .setMaxConnPerRoute(MAX_CONNECTIONS_PER_HOST)
                .setDefaultConnectionConfig(
                    ConnectionConfig.custom()
                        .setConnectTimeout(timeout)
                        .setSocketTimeout(timeout)
                        .build())
                .setConnectionFactory(
                    ManagedHttpClientConnectionFactory.builder()
                        .http1Config(
                            Http1Config.custom()
                                .setMaxHeaderCount(MAX_HEADER_COUNT)
                                .setMaxLineLength(MAX_LINE_LENGTH)
                                .build())
                        .build())
                .build())
        .setDefaultRequestConfig(
            RequestConfig.custom()
                .setConnectionRequestTimeout(timeout)
                .setResponseTimeout(timeout)
                .build())
        .setUserAgent("MicrothonLinkReader/1.0")
        .disableRedirectHandling()
        .disableAutomaticRetries()
        .disableCookieManagement()
        .disableAuthCaching()
        .build();
  }

  @FunctionalInterface
  private interface ResponseReader<T> {
    T read(URI uri, ClassicHttpResponse response) throws IOException;
  }

  /** 검사한 IP로만 접속하게 함 */
  private record PolicyDnsResolver(ExternalAddressPolicy policy) implements DnsResolver {

    @Override
    public InetAddress[] resolve(String host) throws UnknownHostException {
      // 클라이언트가 한글로 되돌린 도메인을 다시 변환
      return policy.resolve(IDN.toASCII(host));
    }

    @Override
    public String resolveCanonicalHostname(String host) {
      return host;
    }
  }
}
