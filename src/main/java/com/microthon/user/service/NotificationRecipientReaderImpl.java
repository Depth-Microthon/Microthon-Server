package com.microthon.user.service;

import com.microthon.notification.dto.NotificationRecipient;
import com.microthon.notification.reader.NotificationRecipientReader;
import com.microthon.user.entity.User;
import com.microthon.user.entity.UserStatus;
import com.microthon.user.repository.UserRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Notification에서 사용할 이메일 수신자 정보를 조회한다.
 *
 * User 엔티티와 UserRepository에 대한 접근은
 * user 패키지 내부에서 처리한다.
 */
@Service
@Primary
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NotificationRecipientReaderImpl implements NotificationRecipientReader {

  private final UserRepository userRepository;

  @Override
  public Optional<NotificationRecipient> findRecipient(Long userId) {
    if (userId == null) {
      return Optional.empty();
    }

    return userRepository.findById(userId)
      .map(NotificationRecipientReaderImpl::toRecipient);
  }

  private static NotificationRecipient toRecipient(User user) {
    return new NotificationRecipient(
      user.getId(),
      user.getEmail(),
      user.getNickname(),
      user.getStatus() == UserStatus.WITHDRAWN
    );
  }
}
