package com.microthon.notification.dto;

import java.util.Map;

// 실패한 이메일을 다시 생성하기 위한 데이터
public record RetryEmailContent(
  String recipientEmail,
  Map<String, Object> templateParams
) {
}
