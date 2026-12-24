package com.microthon.global.security;

import com.microthon.global.config.GlobalProperties;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

/** 로그인 세션 쿠키 생성 */
@Component
@RequiredArgsConstructor
public class LoginCookie {

  public static final String NAME = "MICROTHON_SESSION";

  /** 로그인 유지 쿠키의 수명. 실제 만료는 서버가 판정 */
  private static final Duration KEEP_MAX_AGE = Duration.ofDays(400);

  private final GlobalProperties properties;

  /**
   * @param keepLoggedIn false면 브라우저를 닫을 때 삭제
   */
  public ResponseCookie create(String token, boolean keepLoggedIn) {
    ResponseCookie.ResponseCookieBuilder cookie = base(token);
    return keepLoggedIn ? cookie.maxAge(KEEP_MAX_AGE).build() : cookie.build();
  }

  /** 로그아웃할 때 쿠키 삭제 */
  public ResponseCookie expire() {
    return base("").maxAge(Duration.ZERO).build();
  }

  private ResponseCookie.ResponseCookieBuilder base(String value) {
    return ResponseCookie.from(NAME, value)
        .httpOnly(true)
        .secure(properties.cookieSecure())
        .sameSite("Lax")
        .path("/");
  }
}
