package com.microthon.notification.service;

import com.microthon.notification.dto.RetryEmailContent;
import com.microthon.notification.entity.EmailLog;
import com.microthon.notification.enums.NotificationType;
import com.microthon.notification.reader.StoredNotificationRetryContentProvider;
import com.microthon.notification.repository.EmailLogRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class StoredNotificationRetryContentProviderTest {

  @Autowired
  private EmailLogService emailLogService;

  @Autowired
  private EmailLogRepository emailLogRepository;

  @Autowired
  private StoredNotificationRetryContentProvider retryContentProvider;

  @Test
  void 이메일_템플릿_파라미터_DB저장_및_복원_테스트() {

    // 1. 테스트 데이터
    String recipientEmail = "retrytest@example.com";
    String dedupKey = "JSON_RETRY_TEST_" + UUID.randomUUID();

    Map<String, Object> params = Map.of(
      "nickname", "테스트 사용자",
      "contestName", "마이크로톤 테스트 대회",
      "details", List.of(
        "대회명: 마이크로톤 테스트 대회",
        "진행 상태: 시작"
      ),
      "link", "https://microthon.co.kr"
    );

    // 2. DB에 이메일 로그와 템플릿 파라미터 저장
    EmailLog savedLog = emailLogService.createIfAbsent(
      null,
      recipientEmail,
      NotificationType.CONTEST_STARTED,
      1L,
      dedupKey,
      params
    ).orElseThrow();

    // 3. DB에서 다시 조회
    EmailLog loadedLog = emailLogRepository
      .findById(savedLog.getId())
      .orElseThrow();

    assertNotNull(loadedLog.getTemplateParamsJson());
    assertFalse(loadedLog.getTemplateParamsJson().isBlank());

    // 4. 실제 Provider를 사용하여 데이터 복원
    RetryEmailContent restored =
      retryContentProvider.rebuild(loadedLog).orElseThrow();

    // 5. 복원 결과 검증
    assertEquals(recipientEmail, restored.recipientEmail());
    assertEquals("테스트 사용자",
      restored.templateParams().get("nickname"));
    assertEquals("마이크로톤 테스트 대회",
      restored.templateParams().get("contestName"));
    assertEquals(
      params.get("details"),
      restored.templateParams().get("details")
    );
    assertEquals(
      "https://microthon.co.kr",
      restored.templateParams().get("link")
    );
  }

  @Test
  void 인증코드와_비밀번호재설정_토큰은_JSON에_저장하지_않는다() {

    String signupCode = "123456";
    String resetToken = "secret-reset-token";

    Map<String, Object> signupParams = Map.of(
      "nickname", "테스트 사용자",
      "code", signupCode,
      "expiresIn", "5분"
    );

    Map<String, Object> resetParams = Map.of(
      "nickname", "테스트 사용자",
      "token", resetToken,
      "link", "https://microthon.co.kr/reset?token=" + resetToken
    );

    EmailLog signupLog = emailLogService.createIfAbsent(
      null,
      "signup@example.com",
      NotificationType.SIGNUP_CODE,
      null,
      "SIGNUP_SECURITY_TEST_" + UUID.randomUUID(),
      signupParams
    ).orElseThrow();

    EmailLog resetLog = emailLogService.createIfAbsent(
      null,
      "reset@example.com",
      NotificationType.PASSWORD_RESET,
      null,
      "RESET_SECURITY_TEST_" + UUID.randomUUID(),
      resetParams
    ).orElseThrow();

    assertTrue(
      signupLog.getTemplateParamsJson() == null
        || signupLog.getTemplateParamsJson().isBlank()
        || !signupLog.getTemplateParamsJson().contains(signupCode)
    );

    assertTrue(
      resetLog.getTemplateParamsJson() == null
        || resetLog.getTemplateParamsJson().isBlank()
        || !resetLog.getTemplateParamsJson().contains(resetToken)
    );
  }
}
