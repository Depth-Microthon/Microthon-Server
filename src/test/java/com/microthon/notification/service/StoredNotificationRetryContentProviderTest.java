package com.microthon.notification.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.microthon.notification.dto.RetryEmailContent;
import com.microthon.notification.entity.EmailLog;
import com.microthon.notification.enums.NotificationType;
import com.microthon.notification.reader.StoredNotificationRetryContentProvider;
import com.microthon.notification.repository.EmailLogRepository;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class StoredNotificationRetryContentProviderTest {

  @Autowired private EmailLogService emailLogService;

  @Autowired private EmailLogRepository emailLogRepository;

  @Autowired private StoredNotificationRetryContentProvider retryContentProvider;

  // 이메일 템플릿 파라미터 DB 저장 및 복원 테스트
  @Test
  void savesAndRestoresEmailTemplateParameters() {

    // 1. 테스트 데이터
    String recipientEmail = "retrytest@example.com";
    String dedupKey = "JSON_RETRY_TEST_" + UUID.randomUUID();

    Map<String, Object> params =
        Map.of(
            "nickname", "테스트 사용자",
            "contestName", "마이크로톤 테스트 대회",
            "details", List.of("대회명: 마이크로톤 테스트 대회", "진행 상태: 시작"),
            "link", "https://microthon.co.kr");

    // 2. DB에 이메일 로그와 템플릿 파라미터 저장
    EmailLog savedLog =
        emailLogService
            .createIfAbsent(
                null, recipientEmail, NotificationType.CONTEST_STARTED, 1L, dedupKey, params)
            .orElseThrow();

    // 3. DB에서 다시 조회
    EmailLog loadedLog = emailLogRepository.findById(savedLog.getId()).orElseThrow();

    assertNotNull(loadedLog.getTemplateParamsJson());
    assertFalse(loadedLog.getTemplateParamsJson().isBlank());

    // 4. 실제 Provider를 사용하여 데이터 복원
    RetryEmailContent restored = retryContentProvider.rebuild(loadedLog).orElseThrow();

    // 5. 복원 결과 검증
    assertEquals(recipientEmail, restored.recipientEmail());
    assertEquals("테스트 사용자", restored.templateParams().get("nickname"));
    assertEquals("마이크로톤 테스트 대회", restored.templateParams().get("contestName"));
    assertEquals(params.get("details"), restored.templateParams().get("details"));
    assertEquals("https://microthon.co.kr", restored.templateParams().get("link"));
  }

  // 인증코드와 비밀번호 재설정 토큰은 JSON에 저장하지 않는다
  @Test
  void doesNotStoreSignupCodeOrPasswordResetTokenInJson() {

    String signupCode = "123456";
    String resetToken = "secret-reset-token";

    Map<String, Object> signupParams =
        Map.of(
            "nickname", "테스트 사용자",
            "code", signupCode,
            "expiresIn", "5분");

    Map<String, Object> resetParams =
        Map.of(
            "nickname",
            "테스트 사용자",
            "token",
            resetToken,
            "link",
            "https://microthon.co.kr/reset?token=" + resetToken);

    EmailLog signupLog =
        emailLogService
            .createIfAbsent(
                null,
                "signup@example.com",
                NotificationType.SIGNUP_CODE,
                null,
                "SIGNUP_SECURITY_TEST_" + UUID.randomUUID(),
                signupParams)
            .orElseThrow();

    EmailLog resetLog =
        emailLogService
            .createIfAbsent(
                null,
                "reset@example.com",
                NotificationType.PASSWORD_RESET,
                null,
                "RESET_SECURITY_TEST_" + UUID.randomUUID(),
                resetParams)
            .orElseThrow();

    assertTrue(
        signupLog.getTemplateParamsJson() == null
            || signupLog.getTemplateParamsJson().isBlank()
            || !signupLog.getTemplateParamsJson().contains(signupCode));

    assertTrue(
        resetLog.getTemplateParamsJson() == null
            || resetLog.getTemplateParamsJson().isBlank()
            || !resetLog.getTemplateParamsJson().contains(resetToken));
  }
}
