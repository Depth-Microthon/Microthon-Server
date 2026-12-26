package com.microthon.notification.service;

import com.microthon.notification.enums.NotificationType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertThrows;

import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.never;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@SpringBootTest
class EmailNotificationValidationTest {

  @Autowired
  private EmailNotificationService emailNotificationService;

  @MockitoBean
  private EmailSender emailSender;

  @MockitoBean
  private EmailTemplateService emailTemplateService;

  // 수신 이메일이 null이면 예외 발생 테스트
  @Test
  void throwsExceptionWhenRecipientEmailIsNull() {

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

  // 수신 이메일이 빈 문자열이면 예외 발생 테스트
  @Test
  void throwsExceptionWhenRecipientEmailIsEmpty() {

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

  // 수신 이메일이 64자를 초과하면 예외 발생 테스트
  @Test
  void throwsExceptionWhenRecipientEmailExceeds64Characters() {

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

  // 잘못된 이메일 형식이면 예외 발생 테스트
  @Test
  void throwsExceptionForInvalidEmailFormat() {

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

  // 정상적인 이메일 형식은 검증을 통과하는 테스트
  @Test
  void acceptsValidEmailFormat() {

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

