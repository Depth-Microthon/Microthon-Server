package com.microthon.notification.service;

import com.microthon.notification.enums.NotificationType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;

// 다른 패키지에서 이메일 알림 기능을 호출하기 위한 Facade 인터페이스
// notification 패키지 내부 구현을 직접 알 필요 없이 이 인터페이스를 통해 이메일 알림을 요청할 수 있음
@Component
@RequiredArgsConstructor
public class NotificationFacade {

  private final EmailNotificationService emailNotificationService;

  /**
   * 사용자 ID를 기준으로 이메일 알림을 발송한다.
   *
   * params 필수 공통 항목:
   * -eventKey: 동일 이벤트에 대한 중복 방지 식별값
   *
   * params 선택 항목:
   * - contestId: 대회 ID
   * - contestName: 대회명
   * - content: 본문
   * - details: 핵심 정보 2~3개
   * - link: 이동할 서비스 URL
   * - actionText: 버튼 문구
   */
  public void send(Long userId, NotificationType type, Map<String, Object> params) {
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
   * 사용자 계정이 아직 생성되지 않은 경우 등 이메일 주소만으로 발송한다.
   *
   * 회원가입 인증 코드 발송 등에 사용한다.
   *
   */
  public void sendToEmail(String email, NotificationType type, Map<String, Object> params) {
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

  // 중복 방지용 이벤트 식별값을 가져온다.
  private String getRequiredEventKey(Map<String, Object> params) {
    Object value = params.get("eventKey");

    if (!(value instanceof String eventKey) || eventKey.isBlank()) {
      throw new IllegalArgumentException("eventKey는 필수입니다.");
    }

    return eventKey.trim();
  }

  // 대회 ID는 선택 항목이다.
  private Long getOptionalContestId(Map<String, Object> params) {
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

    throw new IllegalArgumentException("contestId는 Long 타입이어야 합니다.");
  }
}
