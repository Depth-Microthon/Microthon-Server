package com.microthon.notification.service;

import com.microthon.notification.dto.NotificationRecipient;
import com.microthon.notification.enums.NotificationType;
import com.microthon.notification.reader.NotificationRecipientReader;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest
class EmailNotificationUserTest {

  @Autowired
  private EmailNotificationService emailNotificationService;

  @MockitoBean
  private EmailSender emailSender;

  @MockitoBean(name = "notificationRecipientReaderImpl")
  private NotificationRecipientReader recipientReader;

  // 탈퇴한 사용자 이메일 발송 차단 테스트
  @Test
  void blocksEmailSendingToWithdrawnUser() {

    // 1. 탈퇴한 사용자 객체 생성
    NotificationRecipient recipient = mock(NotificationRecipient.class);

    when(recipient.userId()).thenReturn(1L);
    when(recipient.email()).thenReturn("test@example.com");
    when(recipient.nickname()).thenReturn("테스트 사용자");
    when(recipient.withdrawn()).thenReturn(true);

    // 2. 사용자 조회 결과 설정
    when(recipientReader.findRecipient(1L))
      .thenReturn(Optional.of(recipient));

    // 3. 이메일 발송 요청
    emailNotificationService.sendToUser(
      1L,
      com.microthon.notification.enums.NotificationType.CONTEST_STARTED,
      1L,
      "WITHDRAWN_USER_TEST",
      Map.of()
    );

    // 4. 이메일 발송이 호출되지 않았는지 확인
    verify(emailSender, never())
      .send(anyString(), anyString(), anyString());

    // 5. 사용자 조회 확인
    verify(recipientReader, times(1)).findRecipient(1L);
  }

  // 존재하지 않는 사용자 이메일 발송 차단 테스트
  @Test
  void blocksEmailSendingToNonExistentUser() {

    // 1. 존재하지 않는 사용자 ID
    Long userId = 999999L;

    // 2. 사용자 조회 결과가 없는 상황 설정
    when(recipientReader.findRecipient(userId))
      .thenReturn(Optional.empty());

    // 3. 이메일 발송 요청
    emailNotificationService.sendToUser(
      userId,
      NotificationType.CONTEST_STARTED,
      1L,
      "NON_EXISTENT_USER_TEST",
      Map.of()
    );

    // 4. 이메일 발송이 호출되지 않았는지 확인
    verify(emailSender, never())
      .send(anyString(), anyString(), anyString());

    // 5. 사용자 조회 확인
    verify(recipientReader, times(1))
      .findRecipient(userId);
  }

  // 사용자 ID가 null이면 예외 발생 테스트
  @Test
  void throwsExceptionWhenUserIdIsNull() {

    assertThrows(
      IllegalArgumentException.class,
      () -> emailNotificationService.sendToUser(
        null,
        NotificationType.CONTEST_STARTED,
        1L,
        "NULL_USER_ID_TEST",
        Map.of()
      )
    );

    verify(recipientReader, never())
      .findRecipient(anyLong());

    verify(emailSender, never())
      .send(anyString(), anyString(), anyString());
  }
}

