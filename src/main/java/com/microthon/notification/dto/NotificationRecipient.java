package com.microthon.notification.dto;

// 이메일 수신 대상 사용자 정보
public record NotificationRecipient(
  Long userId,
  String email,
  String nickname,
  boolean withdrawn
) {
}
