package com.microthon.notification.service;

// 이메일 발송 인터페이스
public interface EmailSender {
  // 이메일을 발송
  void send(String recipientEmail, String subject, String html);
}
