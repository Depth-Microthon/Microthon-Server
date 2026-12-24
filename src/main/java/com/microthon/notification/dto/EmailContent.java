package com.microthon.notification.dto;

// 이메일 제목과 HTML 본문을 전달하는 DTO
public record EmailContent(
  String subject,
  String html) {
}
