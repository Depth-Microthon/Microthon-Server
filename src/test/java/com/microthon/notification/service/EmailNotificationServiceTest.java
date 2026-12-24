package com.microthon.notification.service;

import com.microthon.notification.enums.NotificationType;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@SpringBootTest
class EmailNotificationServiceTest {

  @Autowired
  private EmailNotificationService emailNotificationService;

  @Test
  void 실제_이메일_발송_테스트() {

    String recipientEmail = "testersang12@gmail.com";

    NotificationType type = NotificationType.CONTEST_STARTED;

    Long contestId = 1L;

    String eventKey = "EMAIL_TEST_" + UUID.randomUUID();

    Map<String, Object> params = Map.of(
      "nickname", "테스트 사용자",
      "contestName", "마이크로톤 테스트 대회",
      "content", "대회가 시작되었습니다. 대회 정보를 확인해 주세요.",
      "details", List.of(
        "대회명: 마이크로톤 테스트 대회",
        "진행 상태: 시작"
      ),
      "actionText", "대회 확인하기",
      "link", "https://microthon.co.kr"
    );

    emailNotificationService.sendToEmail(
      recipientEmail,
      type,
      contestId,
      eventKey,
      params
    );
  }

  @Test
  void 동일한_이벤트_중복_발송_방지_테스트() {

    String recipientEmail = "testersang12@gmail.com";
    NotificationType type = NotificationType.CONTEST_STARTED;
    Long contestId = 1L;

    // 두 번 호출할 때 동일한 eventKey 사용
    String eventKey = "EMAIL_DEDUP_TEST_001";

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

    // 동일한 요청 두 번 실행
    emailNotificationService.sendToEmail(
      recipientEmail, type, contestId, eventKey, params
    );

    emailNotificationService.sendToEmail(
      recipientEmail, type, contestId, eventKey, params
    );
  }
}
