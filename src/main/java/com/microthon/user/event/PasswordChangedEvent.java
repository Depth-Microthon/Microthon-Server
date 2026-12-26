package com.microthon.user.event;

// 비밀번호 변경 완료 이벤트
public record PasswordChangedEvent(
  Long userId,
  String changedAt
) {}
