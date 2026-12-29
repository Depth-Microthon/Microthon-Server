package com.microthon.notification.reader;

import com.microthon.notification.dto.NotificationRecipient;
import java.util.Optional;

/**
 * 사용자 정보를 조회하기 위한 Reader 인터페이스
 *
 * <p>실제 구현은 추후 user 패키지에서 담당 Notification 패키지는 User Repository를 직접 사용하지 않음
 */
public interface NotificationRecipientReader {

  /**
   * 사용자 ID로 이메일 수신 대상 정보를 조회
   *
   * <p>탈퇴 여부도 함께 반환해야 함
   */
  Optional<NotificationRecipient> findRecipient(Long userId);
}
