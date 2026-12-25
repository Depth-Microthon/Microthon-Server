package com.microthon.auth.service;

/** 인증 메일 발송 */
public interface AuthMailSender {

  void sendSignupCode(String email, String code);

  void sendPasswordReset(String email, String token);
}
