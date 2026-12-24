
package com.microthon.notification.service;

import com.microthon.notification.enums.NotificationType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@SpringBootTest
class EmailNotificationValidationTest {

  @Autowired
  private EmailNotificationService emailNotificationService;

  @MockitoBean
  private EmailSender emailSender;

  @MockitoBean
  private EmailTemplateService emailTemplateService;

  @Test
  void 수신_이메일이_null이면_예외_발생_테스트() {

    assertThrows(
      IllegalArgumentException.class,
      () -> emailNotificationService.sendToEmail(
        null,
        NotificationType.CONTEST_STARTED,
        1L,
        "NULL_EMAIL_TEST",
        Map.of()
      )
    );

    verify(emailSender, never())
      .send(anyString(), anyString(), anyString());
  }

  @Test
  void 수신_이메일이_빈_문자열이면_예외_발생_테스트() {

    assertThrows(
      IllegalArgumentException.class,
      () -> emailNotificationService.sendToEmail(
        "",
        NotificationType.CONTEST_STARTED,
        1L,
        "EMPTY_EMAIL_TEST",
        Map.of()
      )
    );

    verify(emailSender, never())
      .send(anyString(), anyString(), anyString());
  }

  @Test
  void 수신_이메일이_64자를_초과하면_예외_발생_테스트() {

    String invalidEmail = "a".repeat(65);

    assertThrows(
      IllegalArgumentException.class,
      () -> emailNotificationService.sendToEmail(
        invalidEmail,
        NotificationType.CONTEST_STARTED,
        1L,
        "LONG_EMAIL_TEST",
        Map.of()
      )
    );

    verify(emailSender, never())
      .send(anyString(), anyString(), anyString());
  }

  @Test
  void 잘못된_이메일_형식이면_예외_발생_테스트() {

    String[] invalidEmails = {
      "test@",
      "hello",
      "abc",
      "test@domain",
      "@domain.com"
    };

    for (String email : invalidEmails) {
      assertThrows(
        IllegalArgumentException.class,
        () -> emailNotificationService.sendToEmail(
          email,
          NotificationType.CONTEST_STARTED,
          1L,
          "INVALID_EMAIL_TEST_" + email,
          Map.of()
        )
      );
    }

    verify(emailSender, never())
      .send(anyString(), anyString(), anyString());
  }

  @Test
  void 정상적인_이메일_형식은_검증을_통과하는_테스트() {

    String validEmail = "test@example.com";

    // 템플릿 생성 단계에서 실패하도록 설정
    // 이메일 검증을 통과하면 템플릿 생성까지 도달함을 확인
    when(emailTemplateService.create(
      eq(NotificationType.CONTEST_STARTED),
      anyMap()
    )).thenThrow(new IllegalStateException("템플릿 테스트"));

    assertThrows(
      IllegalStateException.class,
      () -> emailNotificationService.sendToEmail(
        validEmail,
        NotificationType.CONTEST_STARTED,
        1L,
        "VALID_EMAIL_TEST",
        Map.of()
      )
    );

    verify(emailTemplateService, times(1))
      .create(eq(NotificationType.CONTEST_STARTED), anyMap());

    verify(emailSender, never())
      .send(anyString(), anyString(), anyString());
  }
}

