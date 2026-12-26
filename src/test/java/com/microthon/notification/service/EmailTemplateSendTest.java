package com.microthon.notification.service;

import com.microthon.notification.enums.NotificationType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Map;
import java.util.UUID;

// 실제 Resend API를 이용한 이메일 발송 테스트 클래스
@SpringBootTest
class EmailTemplateSendTest {

  private static final String TEST_EMAIL = "테스트에 사용할 본인의 실제 이메일을 여기에다가 작성@example.com";

  @Autowired
  private EmailNotificationService emailNotificationService;

  // 대표 5개 알림 유형 실제 이메일 발송 테스트
  @Test
  void sendsEmailsForFiveRepresentativeNotificationTypes()
    throws InterruptedException {

    List<NotificationType> types = List.of(
      NotificationType.SIGNUP_CODE,
      NotificationType.PASSWORD_RESET,
      NotificationType.INVITATION_RECEIVED,
      NotificationType.CONTEST_STARTED,
      NotificationType.RESULT_ANNOUNCED
    );

    for (NotificationType type : types) {

      Map<String, Object> params;

      if (type == NotificationType.SIGNUP_CODE) {
        // 회원가입 인증 코드 전용 파라미터
        params = Map.of(
          "nickname", "테스트 사용자",
          "code", "123456",
          "expiresIn", "5분"
        );
      } else {
        // 일반 알림 공통 파라미터
        params = Map.of(
          "nickname", "테스트 사용자",
          "details", List.of(
            "알림 유형: " + type.name(),
            "대회명: Microthon"
          ),
          "link", "https://microthon.co.kr",
          "contestName", "이메일 발송 테스트"
        );
      }

      System.out.println("이메일 발송 시작: " + type);

      emailNotificationService.sendToEmail(
        TEST_EMAIL,
        type,
        1L,
        "EMAIL_SEND_TEST_" + type.name()
          + "_" + UUID.randomUUID(),
        params
      );

      Thread.sleep(600);
    }
  }
}
