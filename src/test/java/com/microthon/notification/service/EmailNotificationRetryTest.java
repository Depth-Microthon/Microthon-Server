package com.microthon.notification.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.microthon.notification.dto.RetryEmailContent;
import com.microthon.notification.entity.EmailLog;
import com.microthon.notification.enums.NotificationType;
import com.microthon.notification.reader.NotificationRetryContentProvider;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
class EmailNotificationRetryTest {

  @Autowired private EmailLogService emailLogService;

  @Autowired private JdbcTemplate jdbcTemplate;

  // 실제 이메일 발송 대신 Mock 사용
  @MockitoBean private EmailSender emailSender;

  // 재시도 콘텐츠 복구 Provider를 Mock으로 대체
  @MockitoBean private NotificationRetryContentProvider retryContentProvider;

  @Autowired private EmailNotificationService emailNotificationService;

  // 이메일 재시도 성공 테스트
  @Test
  void retriesEmailSuccessfully() {

    String recipientEmail = "test@example.com";
    String dedupKey = "EMAIL_RETRY_TEST_" + UUID.randomUUID();

    // 1. 재시도에 필요한 템플릿 데이터 설정
    Map<String, Object> params =
        Map.of(
            "nickname", "테스트 사용자",
            "contestName", "마이크로톤 테스트 대회",
            "content", "이메일 재시도 테스트입니다.",
            "details", List.of("대회명: 마이크로톤 테스트 대회", "진행 상태: 시작"),
            "actionText", "대회 확인하기",
            "link", "https://microthon.co.kr");

    // 2. 실패한 이메일 발송 기록 생성
    EmailLog emailLog =
        emailLogService
            .createIfAbsent(
                null, recipientEmail, NotificationType.CONTEST_STARTED, 1L, dedupKey, params)
            .orElseThrow();

    // 3. 실패 상태 기록
    emailLogService.markFailure(emailLog.getId());

    // 4. 마지막 발송 시각을 11분 전으로 변경
    jdbcTemplate.update(
        "UPDATE email_log SET sent_at = ? WHERE id = ?",
        Timestamp.valueOf(LocalDateTime.now().minusMinutes(11)),
        emailLog.getId());

    // 5. 재시도 콘텐츠 설정
    RetryEmailContent retryContent = new RetryEmailContent(recipientEmail, params);

    when(retryContentProvider.rebuild(any(EmailLog.class))).thenReturn(Optional.of(retryContent));

    // 6. 재시도 실행
    emailNotificationService.retryDueEmails();

    // 7. DB에서 재시도 결과 확인
    EmailLog updatedLog = emailLogService.findById(emailLog.getId()).orElseThrow();

    // 재시도 성공 여부
    assertTrue(updatedLog.isSucceeded());

    // 재시도 횟수 1회 확인
    assertEquals(1, updatedLog.getRetryCount());

    // EmailSender가 한 번 호출됐는지 확인
    verify(emailSender, times(1)).send(eq(recipientEmail), anyString(), anyString());
  }

  // 이메일 재시도 실패 테스트
  @Test
  void failsEmailRetry() {

    String recipientEmail = "테스트에 사용할 본인의 실제 이메일을 여기에다가 작성@example.com";
    String dedupKey = "EMAIL_RETRY_FAILURE_TEST_" + UUID.randomUUID();

    // 1. 재시도에 필요한 템플릿 데이터
    Map<String, Object> params =
        Map.of(
            "nickname", "테스트 사용자",
            "contestName", "마이크로톤 테스트 대회",
            "content", "이메일 재시도 실패 테스트입니다.",
            "details", List.of("대회명: 마이크로톤 테스트 대회", "진행 상태: 시작"),
            "actionText", "대회 확인하기",
            "link", "https://microthon.co.kr");

    // 2. 실패 상태의 이메일 로그 생성
    EmailLog emailLog =
        emailLogService
            .createIfAbsent(
                null, recipientEmail, NotificationType.CONTEST_STARTED, 1L, dedupKey, params)
            .orElseThrow();

    // 3. 최초 발송 실패 상태 기록
    emailLogService.markFailure(emailLog.getId());

    // 4. 재시도 대상이 되도록 발송 시간을 11분 전으로 변경
    jdbcTemplate.update(
        "UPDATE email_log SET sent_at = ? WHERE id = ?",
        Timestamp.valueOf(LocalDateTime.now().minusMinutes(11)),
        emailLog.getId());

    // 5. 재시도 콘텐츠 설정
    RetryEmailContent retryContent = new RetryEmailContent(recipientEmail, params);

    when(retryContentProvider.rebuild(any(EmailLog.class))).thenReturn(Optional.of(retryContent));

    // 6. 재시도 시 이메일 발송 실패하도록 설정
    doThrow(new EmailSendException("재시도 발송 실패", null))
        .when(emailSender)
        .send(anyString(), anyString(), anyString());

    // 7. 재시도 실행
    emailNotificationService.retryDueEmails();

    // 8. DB 상태 확인
    EmailLog updatedLog = emailLogService.findById(emailLog.getId()).orElseThrow();

    assertFalse(updatedLog.isSucceeded());
    assertEquals(1, updatedLog.getRetryCount());

    // 9. 이메일 발송이 한 번 시도되었는지 확인
    verify(emailSender, times(1)).send(eq(recipientEmail), anyString(), anyString());
  }

  // 이메일 10분이 지나지 않으면 재시도 하지 않는다
  @Test
  void doesNotRetryBeforeTenMinute() {

    String recipientEmail = "테스트에 사용할 본인의 실제 이메일을 여기에다가 작성@example.com";
    String dedupKey = "EMAIL_RETRY_BEFORE_10MIN_" + UUID.randomUUID();

    Map<String, Object> params =
        Map.of(
            "nickname", "테스트 사용자",
            "contestName", "마이크로톤 테스트 대회",
            "details", List.of("대회명: 마이크로톤 테스트 대회"),
            "actionText", "대회 확인하기",
            "link", "https://microthon.co.kr");

    EmailLog emailLog =
        emailLogService
            .createIfAbsent(
                null, recipientEmail, NotificationType.CONTEST_STARTED, 1L, dedupKey, params)
            .orElseThrow();

    emailLogService.markFailure(emailLog.getId());

    jdbcTemplate.update(
        "UPDATE email_log SET sent_at = ? WHERE id = ?",
        Timestamp.valueOf(LocalDateTime.now().minusMinutes(5)),
        emailLog.getId());

    emailNotificationService.retryDueEmails();

    EmailLog updatedLog = emailLogService.findById(emailLog.getId()).orElseThrow();

    assertFalse(updatedLog.isSucceeded());
    assertEquals(0, updatedLog.getRetryCount());

    verify(emailSender, never()).send(anyString(), anyString(), anyString());
  }

  // 이미 재시도 한 메일은 다시 재시도 하지 않는다
  @Test
  void doesNotRetryAlreadyRetriedEmail() {

    String recipientEmail = "테스트에 사용할 본인의 실제 이메일을 여기에다가 작성@example.com";
    String dedupKey = "EMAIL_RETRY_ALREADY_" + UUID.randomUUID();

    Map<String, Object> params =
        Map.of(
            "nickname", "테스트 사용자",
            "contestName", "마이크로톤 테스트 대회",
            "details", List.of("대회명: 마이크로톤 테스트 대회"),
            "actionText", "대회 확인하기",
            "link", "https://microthon.co.kr");

    EmailLog emailLog =
        emailLogService
            .createIfAbsent(
                null, recipientEmail, NotificationType.CONTEST_STARTED, 1L, dedupKey, params)
            .orElseThrow();

    emailLogService.markFailure(emailLog.getId());

    // 이미 재시도한 상태로 설정
    jdbcTemplate.update(
        "UPDATE email_log SET retry_count = 1, sent_at = ? WHERE id = ?",
        Timestamp.valueOf(LocalDateTime.now().minusMinutes(11)),
        emailLog.getId());

    emailNotificationService.retryDueEmails();

    EmailLog updatedLog = emailLogService.findById(emailLog.getId()).orElseThrow();

    assertFalse(updatedLog.isSucceeded());
    assertEquals(1, updatedLog.getRetryCount());

    verify(emailSender, never()).send(anyString(), anyString(), anyString());
  }

  // 재시도 콘텐츠가 없으면 이메일을 발송하지 않는다
  @Test
  void doesNotSendEmailWhenRetryContentIsMissing() {

    String recipientEmail = "테스트에 사용할 본인의 실제 이메일을 여기에다가 작성@example.com";
    String dedupKey = "EMAIL_RETRY_NO_CONTENT_" + UUID.randomUUID();

    Map<String, Object> params =
        Map.of(
            "nickname", "테스트 사용자",
            "contestName", "마이크로톤 테스트 대회",
            "details", List.of("대회명: 마이크로톤 테스트 대회"),
            "actionText", "대회 확인하기",
            "link", "https://microthon.co.kr");

    EmailLog emailLog =
        emailLogService
            .createIfAbsent(
                null, recipientEmail, NotificationType.CONTEST_STARTED, 1L, dedupKey, params)
            .orElseThrow();

    emailLogService.markFailure(emailLog.getId());

    jdbcTemplate.update(
        "UPDATE email_log SET sent_at = ? WHERE id = ?",
        Timestamp.valueOf(LocalDateTime.now().minusMinutes(11)),
        emailLog.getId());

    when(retryContentProvider.rebuild(any(EmailLog.class))).thenReturn(Optional.empty());

    emailNotificationService.retryDueEmails();

    EmailLog updatedLog = emailLogService.findById(emailLog.getId()).orElseThrow();

    // 발송되지 않았는지 확인
    verify(emailSender, never()).send(anyString(), anyString(), anyString());

    // 성공 처리되지 않았는지 확인
    assertFalse(updatedLog.isSucceeded());

    // 현재 구현은 콘텐츠 복구 전에 재시도 횟수를 증가시킴
    assertEquals(1, updatedLog.getRetryCount());
  }
}
