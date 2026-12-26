package com.microthon.user.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.microthon.notification.dto.NotificationRecipient;
import com.microthon.user.entity.User;
import com.microthon.user.entity.UserStatus;
import com.microthon.user.repository.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NotificationRecipientReaderImplTest {

  @Mock
  private UserRepository userRepository;

  @Mock
  private User user;

  @InjectMocks
  private NotificationRecipientReaderImpl recipientReader;

  // 활성 사용자를 이메일 수신자로 조회한다
  @Test
  void findsActiveUserAsEmailRecipient() {
    // given
    when(user.getStatus()).thenReturn(UserStatus.ACTIVE);
    when(userRepository.findById(1L)).thenReturn(Optional.of(user));
    when(user.getId()).thenReturn(1L);
    when(user.getEmail()).thenReturn("test@microthon.co.kr");
    when(user.getNickname()).thenReturn("테스트유저");

    // when
    Optional<NotificationRecipient> result = recipientReader.findRecipient(1L);

    // then
    assertThat(result).isPresent();
    assertThat(result.get().userId()).isEqualTo(1L);
    assertThat(result.get().email()).isEqualTo("test@microthon.co.kr");
    assertThat(result.get().nickname()).isEqualTo("테스트유저");
    assertThat(result.get().withdrawn()).isFalse();

    verify(userRepository).findById(1L);
  }

  // 탈퇴한 사용자는 withdrawn이 true인 수신자로 조회한다
  @Test
  void findsWithdrawnUserWithWithdrawnFlag() {
    // given
    when(user.getStatus()).thenReturn(UserStatus.WITHDRAWN);
    when(userRepository.findById(1L)).thenReturn(Optional.of(user));
    when(user.getId()).thenReturn(1L);
    when(user.getEmail()).thenReturn("test@microthon.co.kr");
    when(user.getNickname()).thenReturn("테스트유저");

    // when
    Optional<NotificationRecipient> result = recipientReader.findRecipient(1L);

    // then
    assertThat(result).isPresent();
    assertThat(result.get().withdrawn()).isTrue();
  }

  // 존재하지 않는 사용자는 empty를 반환한다
  @Test
  void returnsEmptyWhenUserDoesNotExist() {
    // given
    when(userRepository.findById(999L)).thenReturn(Optional.empty());

    // when
    Optional<NotificationRecipient> result = recipientReader.findRecipient(999L);

    // then
    assertThat(result).isEmpty();
  }

  // 사용자ID가 null이면 empty를 반환한다
  @Test
  void returnsEmptyWhenUserIdIsNull() {
    // when
    Optional<NotificationRecipient> result = recipientReader.findRecipient(null);

    // then
    assertThat(result).isEmpty();
  }
}
