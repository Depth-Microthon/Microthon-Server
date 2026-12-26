package com.microthon.notification.service;

import com.microthon.notification.enums.NotificationType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@SpringBootTest
class EmailNotificationDeduplicationTest {

  @Autowired
  private EmailNotificationService emailNotificationService;

  @MockitoBean
  private EmailSender emailSender;

  // 동일한 이벤트는 한 번만 발송한다
  @Test
  void sendsDuplicateEventOnlyOnce() {

    String recipientEmail = "test@example.com";

    String eventKey = "DEDUP_TEST_" + UUID.randomUUID();

    Map<String, Object> params = Map.of(
      "nickname", "테스트 사용자",
      "contestName", "마이크로톤 테스트 대회",
      "content", "중복 발송 테스트입니다.",
      "details", List.of(
        "대회명: 마이크로톤 테스트 대회",
        "진행 상태: 시작"
      ),
      "actionText", "대회 확인하기",
      "link", "https://microthon.co.kr"
    );

    // 동일 이벤트를 두 번 요청
    emailNotificationService.sendToEmail(
      recipientEmail,
      NotificationType.CONTEST_STARTED,
      1L,
      eventKey,
      params
    );

    emailNotificationService.sendToEmail(
      recipientEmail,
      NotificationType.CONTEST_STARTED,
      1L,
      eventKey,
      params
    );

    // 실제 이메일 발송은 한 번만 수행되어야 함
    verify(emailSender, times(1))
      .send(
        eq(recipientEmail),
        anyString(),
        anyString()
      );
  }
}
