package com.microthon.global.link;

import com.microthon.global.link.ExternalLinkException.Reason;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Component;

/** 접속해도 되는 외부 주소인지 검사 */
@Component
class ExternalAddressPolicy {

  private static final Set<Integer> PORTS = Set.of(-1, 80, 443);

  /** 막을 IPv4 대역 */
  private static final List<Cidr> BLOCKED_V4 =
      List.of(
          Cidr.of("0.0.0.0", 8),
          Cidr.of("10.0.0.0", 8),
          Cidr.of("100.64.0.0", 10),
          Cidr.of("127.0.0.0", 8),
          Cidr.of("169.254.0.0", 16),
          Cidr.of("172.16.0.0", 12),
          Cidr.of("192.0.0.0", 24),
          Cidr.of("192.0.2.0", 24),
          Cidr.of("192.88.99.0", 24),
          Cidr.of("192.168.0.0", 16),
          Cidr.of("198.18.0.0", 15),
          Cidr.of("198.51.100.0", 24),
          Cidr.of("203.0.113.0", 24),
          Cidr.of("224.0.0.0", 4),
          Cidr.of("240.0.0.0", 4));

  /** 허용할 IPv6 대역. BLOCKED_V6은 제외 */
  private static final Cidr GLOBAL_V6 = Cidr.of("2000::", 3);

  private static final List<Cidr> BLOCKED_V6 =
      List.of(
          Cidr.of("2001::", 23),
          Cidr.of("2001:db8::", 32),
          Cidr.of("2002::", 16),
          Cidr.of("3fff::", 20));

  /** 프로토콜, 포트, 주소 형식 검사 */
  void assertAllowed(URI uri) {
    String scheme = uri.getScheme();
    if (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme)) {
      throw blocked("http와 https만 접속합니다");
    }
    if (uri.getHost() == null || uri.getRawUserInfo() != null) {
      throw blocked("올바르지 않은 주소입니다");
    }
    if (!allowsPort(uri.getPort())) {
      throw blocked("80과 443 포트만 접속합니다");
    }
  }

  /** 도메인의 IP 조회. 하나라도 내부 주소면 차단 */
  InetAddress[] resolve(String host) throws UnknownHostException {
    InetAddress[] addresses = lookup(host);
    for (InetAddress address : addresses) {
      if (!allowsAddress(address)) {
        throw blocked("내부 주소에는 접속하지 않습니다");
      }
    }
    return addresses;
  }

  boolean allowsPort(int port) {
    return PORTS.contains(port);
  }

  boolean allowsAddress(InetAddress address) {
    if (address instanceof Inet4Address) {
      return BLOCKED_V4.stream().noneMatch(cidr -> cidr.contains(address));
    }
    return GLOBAL_V6.contains(address)
        && BLOCKED_V6.stream().noneMatch(cidr -> cidr.contains(address));
  }

  InetAddress[] lookup(String host) throws UnknownHostException {
    return InetAddress.getAllByName(host);
  }

  private static ExternalLinkException blocked(String message) {
    return new ExternalLinkException(Reason.BLOCKED, message);
  }

  private record Cidr(byte[] network, int prefixLength) {

    static Cidr of(String network, int prefixLength) {
      return new Cidr(InetAddress.ofLiteral(network).getAddress(), prefixLength);
    }

    boolean contains(InetAddress address) {
      byte[] bytes = address.getAddress();
      if (bytes.length != network.length) {
        return false;
      }
      for (int bit = 0; bit < prefixLength; bit++) {
        int mask = 0x80 >> (bit % 8);
        if ((bytes[bit / 8] & mask) != (network[bit / 8] & mask)) {
          return false;
        }
      }
      return true;
    }
  }
}
