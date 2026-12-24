package com.microthon.global.security;

import com.microthon.global.error.CommonErrorCode;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Clock;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/** 1분 요청 제한. 로그인하면 사용자별, 아니면 IP별로 이 서버의 메모리에서 셈 */
@RequiredArgsConstructor
class RequestLimitFilter extends OncePerRequestFilter {

  private static final long WINDOW_MILLIS = Duration.ofMinutes(1).toMillis();
  private static final String HEALTH_PATH = "/actuator/health";

  private final int limit;
  private final Clock clock;
  private final SecurityErrorHandler errorHandler;

  /** 최근 1분 동안의 요청 시각 */
  private final ConcurrentMap<String, Deque<Long>> requestTimes = new ConcurrentHashMap<>();

  private final AtomicLong nextCleanupAt = new AtomicLong();

  /** 상태 확인은 제외 */
  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    return HEALTH_PATH.equals(request.getRequestURI());
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    long now = clock.millis();
    removeOldKeys(now);
    if (tryAcquire(getKey(request), now)) {
      filterChain.doFilter(request, response);
    } else {
      errorHandler.write(response, CommonErrorCode.TOO_MANY_REQUESTS);
    }
  }

  int getKeyCount() {
    return requestTimes.size();
  }

  private boolean tryAcquire(String key, long now) {
    boolean[] acquired = new boolean[1];
    // compute로 동시 요청도 정확히 셈
    requestTimes.compute(
        key,
        (ignored, previous) -> {
          Deque<Long> times = previous == null ? new ArrayDeque<>() : previous;
          while (!times.isEmpty() && isOld(times.peekFirst(), now)) {
            times.removeFirst();
          }
          if (times.size() < limit) {
            times.addLast(now);
            acquired[0] = true;
          }
          return times;
        });
    return acquired[0];
  }

  /** 오래된 기록을 1분마다 삭제 */
  private void removeOldKeys(long now) {
    long cleanupAt = nextCleanupAt.get();
    if (now < cleanupAt || !nextCleanupAt.compareAndSet(cleanupAt, now + WINDOW_MILLIS)) {
      return;
    }
    for (String key : requestTimes.keySet()) {
      requestTimes.computeIfPresent(
          key, (ignored, times) -> times.isEmpty() || isOld(times.peekLast(), now) ? null : times);
    }
  }

  private static boolean isOld(long requestedAt, long now) {
    return requestedAt <= now - WINDOW_MILLIS;
  }

  private static String getKey(HttpServletRequest request) {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    return authentication != null && authentication.getPrincipal() instanceof LoginUser loginUser
        ? "user:" + loginUser.userId()
        : "ip:" + request.getRemoteAddr();
  }
}
