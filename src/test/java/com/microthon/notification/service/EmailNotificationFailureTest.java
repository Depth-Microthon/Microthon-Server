package com.microthon.notification.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.microthon.notification.entity.EmailLog;
import com.microthon.notification.enums.NotificationType;
import com.microthon.notification.provided.EmailSendException;
import com.microthon.notification.repository.EmailLogRepository;
import com.microthon.notification.util.EmailDedupKeyGenerator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
class EmailNotificationFailureTest {

  @Autowired private EmailNotificationService emailNotificationService;

  @Autowired private EmailLogRepository emailLogRepository;

  @Autowired private EmailDedupKeyGenerator dedupKeyGenerator;

  @MockitoBean private EmailSender emailSender;

  // 이메일 발송 실패 기록 테스트
  @Test
  void recordsEmailSendFailure() {

    doThrow(new EmailSendException("테스트 발송 실패", null))
        .when(emailSender)
        .send(anyString(), anyString(), anyString());

    String recipientEmail = "test@example.com";
    String eventKey = "EMAIL_FAILURE_TEST_" + UUID.randomUUID();

    NotificationType type = NotificationType.CONTEST_STARTED;
    Long contestId = 1L;

    Map<String, Object> params =
        Map.of(
            "nickname", "테스트 사용자",
            "contestName", "마이크로톤 테스트 대회",
            "content", "발송 실패 테스트입니다.",
            "details", List.of("대회명: 마이크로톤 테스트 대회", "진행 상태: 시작"),
            "actionText", "대회 확인하기",
            "link", "https://microthon.co.kr");

    emailNotificationService.sendToEmail(recipientEmail, type, contestId, eventKey, params);

    // EmailSender 호출 확인
    verify(emailSender, times(1)).send(anyString(), anyString(), anyString());

    // 서비스와 동일한 방식으로 dedupKey 생성
    String dedupKey = dedupKeyGenerator.generate(type, null, recipientEmail, contestId, eventKey);

    // 해당 이벤트의 발송 이력 조회
    EmailLog emailLog =
        emailLogRepository.findAll().stream()
            .filter(log -> dedupKey.equals(log.getDedupKey()))
            .findFirst()
            .orElseThrow(() -> new AssertionError("이메일 발송 이력이 저장되지 않았습니다."));

    // 실패 상태 확인
    assertFalse(emailLog.isSucceeded());

    // 최초 발송 실패이므로 재시도 횟수는 0
    assertEquals(0, emailLog.getRetryCount());

    // 발송 시각 기록 확인
    assertNotNull(emailLog.getSentAt());
  }

  // 회원가입 인증 코드 이메일 발송 실패 시 EmailSendException을 발생시킨다
  @Test
  void sendSignupCodeFailureThrowsEmailSendException() {

    // given
    String email = "test@example.com";
    String eventKey = "test-event-key";

    Map<String, Object> params =
        Map.of(
            "eventKey", eventKey,
            "code", "123456",
            "expiresIn", "5분");

    doThrow(new EmailSendException("Resend 발송 실패", new RuntimeException()))
        .when(emailSender)
        .send(anyString(), anyString(), anyString());

    // when & then
    assertThrows(
        EmailSendException.class,
        () ->
            emailNotificationService.sendToEmail(
                email, NotificationType.SIGNUP_CODE, null, eventKey, params));

    // 이메일 발송 시도 확인
    verify(emailSender).send(anyString(), anyString(), anyString());
  }
}
