package com.microthon.auth.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** 가짜 메일 발송. NotificationFacade가 나오면 교체 */
@Slf4j
@Component
@Profile("local")
public class StubAuthMailSender implements AuthMailSender {

  @Override
  public void sendSignupCode(String email, String code) {
    log.info("[가짜 메일] {} 인증 코드: {}", email, code);
  }

  @Override
  public void sendPasswordReset(String email, String token) {
    log.info("[가짜 메일] {} 비밀번호 재설정 토큰: {}", email, token);
  }
}
