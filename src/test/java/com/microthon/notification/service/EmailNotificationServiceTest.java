package com.microthon.notification.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.microthon.notification.entity.EmailLog;
import com.microthon.notification.enums.NotificationType;
import com.microthon.notification.repository.EmailLogRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

// 실제 Resend API를 이용한 이메일 발송 테스트 클래스
@SpringBootTest
class EmailNotificationServiceTest {

  @Autowired private EmailNotificationService emailNotificationService;

  @Autowired private EmailLogRepository emailLogRepository;

  private static final String TEST_EMAIL = "테스트에 사용할 본인의 실제 이메일을 여기에다가 작성@example.com";

  // 실제 이메일 발송 및 이력 저장 테스트
  @Test
  @DisplayName("실제 Resend 이메일 발송 및 발송 이력 저장")
  void sendsEmailAndSavesLog() {

    NotificationType type = NotificationType.CONTEST_STARTED;
    Long contestId = 1L;

    String eventKey = "EMAIL_TEST_" + UUID.randomUUID();

    Map<String, Object> params =
        Map.of(
            "nickname", "테스트 사용자",
            "contestName", "마이크로톤 테스트 대회",
            "content", "대회가 시작되었습니다.",
            "details", List.of("대회명: 마이크로톤 테스트 대회", "진행 상태: 시작"),
            "actionText", "대회 확인하기",
            "link", "https://microthon.co.kr");

    LocalDateTime testStartedAt = LocalDateTime.now();

    emailNotificationService.sendToEmail(TEST_EMAIL, type, contestId, eventKey, params);

    EmailLog emailLog =
        emailLogRepository.findAll().stream()
            .filter(log ->
                TEST_EMAIL.equals(log.getRecipientEmail())
                    && type == log.getType()
                    && log.getSentAt() != null
                    && !log.getSentAt().isBefore(testStartedAt))
            .reduce((first, second) -> second)
            .orElseThrow(() -> new AssertionError("이메일 발송 기록을 찾을 수 없습니다."));

    assertNotNull(emailLog.getId());
    assertTrue(emailLog.isSucceeded());
    assertEquals(TEST_EMAIL, emailLog.getRecipientEmail());
    assertEquals(type, emailLog.getType());
  }
}
