package com.microthon.user.event;

import com.microthon.notification.enums.NotificationType;
import com.microthon.notification.service.NotificationFacade;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class PasswordChangedEventListener {

  private final NotificationFacade notificationFacade;

  @Async
  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void handle(PasswordChangedEvent event) {

    try {
      notificationFacade.send(
          event.userId(),
          NotificationType.PASSWORD_CHANGED,
          Map.of(
              "eventKey",
              UUID.randomUUID().toString(),

              // TODO: 실제 계정 보안 확인 페이지가 준비되면 교체 예정
              "link",
              "https://microthon.co.kr",
              "content",
              "Microthon 계정의 비밀번호가 변경되었습니다. 본인이 변경한 것이 아니라면 계정 보안을 확인해 주세요.",
              "details",
              List.of("비밀번호 변경 일시: " + event.changedAt(), "본인이 변경한 것이 아니라면 계정 보안을 확인해 주세요.")));

    } catch (Exception e) {
      log.error("비밀번호 변경 알림 발송 처리 중 오류가 발생했습니다. userId={}", event.userId(), e);
    }
  }
}
