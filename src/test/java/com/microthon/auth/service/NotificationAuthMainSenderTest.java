package com.microthon.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;

import com.microthon.auth.error.AuthErrorCode;
import com.microthon.global.error.BusinessException;
import com.microthon.notification.enums.NotificationType;
import com.microthon.notification.provided.EmailSendException;
import com.microthon.notification.service.NotificationFacade;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
class NotificationAuthMainSenderTest {

  @Autowired private NotificationAuthMailSender notificationAuthMailSender;

  @MockitoBean private NotificationFacade notificationFacade;

  @Test
  @DisplayName("회원가입 인증 코드 발송 실패 시 BusinessException으로 변환한다")
  void sendSignupCodeFailureThrowsBusinessException() {

    // given
    String email = "test@example.com";
    String code = "123456";

    doThrow(new EmailSendException("회원가입 인증 코드 이메일 발송 실패", new RuntimeException()))
        .when(notificationFacade)
        .sendToEmail(eq(email), eq(NotificationType.SIGNUP_CODE), anyMap());

    // when
    BusinessException exception =
        assertThrows(
            BusinessException.class, () -> notificationAuthMailSender.sendSignupCode(email, code));

    // then
    assertEquals(AuthErrorCode.EMAIL_NOT_SEND, exception.getErrorCode());
  }
}
