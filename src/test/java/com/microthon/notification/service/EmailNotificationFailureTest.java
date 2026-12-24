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
import static org.mockito.Mockito.*;

@SpringBootTest
public class EmailNotificationFailureTest {

  @Autowired
  private EmailNotificationService emailNotificationService;

  // 실제 EmailSender 대신 Mock 객체 사용
  @MockitoBean
  private EmailSender emailSender;

  @Test
  void 이메일_발송_실패_기록_테스트() {

    // 이메일 발송 시 예외가 발생하도록 설정
    doThrow(new EmailSendException("테스트 발송 실패", null))
      .when(emailSender)
      .send(anyString(), anyString(), anyString());

    String recipientEmail = "testersang12@gmail.com";

    // 중복 발송 방지에 걸리지 않도록 고유한 이벤트 키 생성
    String eventKey = "EMAIL_FAILURE_TEST_" + UUID.randomUUID();

    Map<String, Object> params = Map.of(
      "nickname", "테스트 사용자",
      "contestName", "마이크로톤 테스트 대회",
      "content", "발송 실패 테스트입니다.",
      "details", List.of(
        "대회명: 마이크로톤 테스트 대회",
        "진행 상태: 시작"
      ),
      "actionText", "대회 확인하기",
      "link", "https://microthon.co.kr"
    );

    // 이메일 발송 요청
    emailNotificationService.sendToEmail(
      recipientEmail,
      NotificationType.CONTEST_STARTED,
      1L,
      eventKey,
      params
    );

    // EmailSender가 실제로 한 번 호출됐는지 검증
    verify(emailSender, times(1))
      .send(anyString(), anyString(), anyString());
  }
}
