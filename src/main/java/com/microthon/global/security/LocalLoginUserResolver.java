package com.microthon.global.security;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** 개발용 로그인. 쿠키 값 {@code local-user-1}은 1번 사용자 */
@Component
@Profile("local")
@ConditionalOnProperty("microthon.global.local-login-enabled")
public class LocalLoginUserResolver implements LoginUserResolver {

  private static final Pattern TOKEN = Pattern.compile("local-user-(\\d{1,18})");

  @Override
  public Optional<LoginUser> resolve(String token) {
    Matcher matcher = TOKEN.matcher(token);
    return matcher.matches()
        ? Optional.of(new LoginUser(Long.valueOf(matcher.group(1))))
        : Optional.empty();
  }
}
