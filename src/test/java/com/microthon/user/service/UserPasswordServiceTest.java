package com.microthon.user.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.microthon.global.error.BusinessException;
import com.microthon.user.dto.PasswordChangeRequest;
import com.microthon.user.entity.User;
import com.microthon.user.event.PasswordChangedEvent;
import com.microthon.user.repository.UserRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserPasswordServiceTest {

  @Mock
  private UserRepository userRepository;

  @Mock
  private PasswordEncoder passwordEncoder;

  @Mock
  private ApplicationEventPublisher eventPublisher;

  private Clock clock;
  private UserPasswordService userPasswordService;

  @BeforeEach
  void setUp() {
    clock = Clock.system(ZoneId.of("Asia/Seoul"));

    userPasswordService = new UserPasswordService(
      userRepository,
      passwordEncoder,
      clock,
      eventPublisher
    );
  }

  @Test
  @DisplayName("현재 비밀번호가 일치하면 비밀번호 변경 이벤트를 발행한다")
  void publishesPasswordChangedEventOnSuccess() {
    // given
    Long userId = 1L;
    String currentPassword = "currentPassword123!";
    String newPassword = "newPassword123!";
    String encodedPassword = "encodedNewPassword";

    PasswordChangeRequest request =
      new PasswordChangeRequest(currentPassword, newPassword);

    User user = org.mockito.Mockito.mock(User.class);

    when(userRepository.findById(userId))
      .thenReturn(Optional.of(user));

    when(user.getPasswordHash())
      .thenReturn("encodedCurrentPassword");

    when(passwordEncoder.matches(
      currentPassword,
      "encodedCurrentPassword"
    )).thenReturn(true);

    when(passwordEncoder.encode(newPassword))
      .thenReturn(encodedPassword);

    // when
    assertDoesNotThrow(
      () -> userPasswordService.changePassword(userId, request)
    );

    // then
    verify(user).changePassword(
      org.mockito.ArgumentMatchers.eq(encodedPassword),
      any(LocalDateTime.class)
    );

    verify(eventPublisher).publishEvent(
      argThat((Object event) ->
        event instanceof PasswordChangedEvent changedEvent
          && changedEvent.userId().equals(userId)
          && changedEvent.changedAt() != null
      )
    );
  }

  @Test
  @DisplayName("현재 비밀번호가 일치하지 않으면 비밀번호 변경 이벤트를 발행하지 않는다")
  void doesNotPublishEventWhenCurrentPasswordIsIncorrect() {
    // given
    Long userId = 1L;
    String currentPassword = "wrongPassword";
    String newPassword = "newPassword123!";

    PasswordChangeRequest request =
      new PasswordChangeRequest(currentPassword, newPassword);

    User user = org.mockito.Mockito.mock(User.class);

    when(userRepository.findById(userId))
      .thenReturn(Optional.of(user));

    when(user.getPasswordHash())
      .thenReturn("encodedCurrentPassword");

    when(passwordEncoder.matches(
      currentPassword,
      "encodedCurrentPassword"
    )).thenReturn(false);

    // when & then
    assertThrows(
      BusinessException.class,
      () -> userPasswordService.changePassword(userId, request)
    );

    verify(user, never()).changePassword(
      any(),
      any(LocalDateTime.class)
    );

    verify(eventPublisher, never()).publishEvent(any());
  }

  // 비밀번호 변경 실패 사용자 없음
  @Test
  @DisplayName("존재하지 않는 사용자라면 비밀번호 변경 이벤트를 발행하지 않는다")
  void doesNotPublishEventWhenUserDoesNotExist() {
    // given
    Long userId = 999L;

    PasswordChangeRequest request =
      new PasswordChangeRequest(
        "currentPassword123!",
        "newPassword123!"
      );

    when(userRepository.findById(userId))
      .thenReturn(Optional.empty());

    // when & then
    assertThrows(
      BusinessException.class,
      () -> userPasswordService.changePassword(userId, request)
    );

    verify(passwordEncoder, never()).matches(any(), any());
    verify(passwordEncoder, never()).encode(any());
    verify(eventPublisher, never()).publishEvent(any());
  }
}
