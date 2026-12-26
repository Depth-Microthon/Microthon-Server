
package com.microthon.notification.service;

import com.microthon.notification.enums.NotificationType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 다른 패키지에서 이메일 알림 기능을 호출하기 위한 Facade
 *
 * 다른 패키지는 EmailNotificationService 등의 내부 구현을
 * 직접 호출하지 않고 이 클래스를 통해 이메일 알림을 요청
 */
@Component
@RequiredArgsConstructor
public class NotificationFacade {

  private final EmailNotificationService emailNotificationService;

  /**
   * 사용자 ID를 기준으로 이메일 알림을 발송
   *
   * params 필수 항목:
   * - eventKey: 동일 이벤트 중복 방지 식별값
   * - link: 이메일 버튼 이동 URL
   * - details: 핵심 정보
   *
   * params 선택 항목:
   * - contestId: 대회 ID
   * - contestName: 대회명
   *
   * 본문 및 버튼 문구는 NotificationType에 따라 결정
   */
  public void send(
    Long userId,
    NotificationType type,
    Map<String, Object> params
  ) {
    validateCommonArguments(userId, type, params);

    String eventKey = getRequiredEventKey(params);
    Long contestId = getOptionalContestId(params);

    emailNotificationService.sendToUser(
      userId,
      type,
      contestId,
      eventKey,
      params
    );
  }

  /**
   * 사용자 계정 생성 전 이메일 주소만으로 발송
   *
   * 회원가입 인증 코드 발송 등에 사용
   */
  public void sendToEmail(
    String email,
    NotificationType type,
    Map<String, Object> params
  ) {
    if (email == null || email.isBlank()) {
      throw new IllegalArgumentException(
        "수신 이메일 주소는 필수입니다."
      );
    }

    if (type == null) {
      throw new IllegalArgumentException(
        "알림 유형은 필수입니다."
      );
    }

    if (params == null) {
      throw new IllegalArgumentException(
        "이메일 파라미터는 필수입니다."
      );
    }

    String eventKey = getRequiredEventKey(params);
    Long contestId = getOptionalContestId(params);

    emailNotificationService.sendToEmail(
      email,
      type,
      contestId,
      eventKey,
      params
    );
  }

  /**
   * 공통 필수 인자를 검증
   */
  private void validateCommonArguments(
    Long userId,
    NotificationType type,
    Map<String, Object> params
  ) {
    if (userId == null) {
      throw new IllegalArgumentException(
        "사용자 ID는 필수입니다."
      );
    }

    if (type == null) {
      throw new IllegalArgumentException(
        "알림 유형은 필수입니다."
      );
    }

    if (params == null) {
      throw new IllegalArgumentException(
        "이메일 파라미터는 필수입니다."
      );
    }
  }

  /**
   * 중복 방지용 이벤트 식별값을 가져온다.
   */
  private String getRequiredEventKey(
    Map<String, Object> params
  ) {
    Object value = params.get("eventKey");

    if (!(value instanceof String eventKey)
      || eventKey.isBlank()) {
      throw new IllegalArgumentException(
        "eventKey는 필수입니다."
      );
    }

    return eventKey.trim();
  }

  /**
   * 대회 ID는 선택 항목
   */
  private Long getOptionalContestId(
    Map<String, Object> params
  ) {
    Object value = params.get("contestId");

    if (value == null) {
      return null;
    }

    if (value instanceof Long contestId) {
      return contestId;
    }

    if (value instanceof Integer contestId) {
      return contestId.longValue();
    }

    throw new IllegalArgumentException(
      "contestId는 Long 또는 Integer 타입이어야 합니다."
    );
  }
}
