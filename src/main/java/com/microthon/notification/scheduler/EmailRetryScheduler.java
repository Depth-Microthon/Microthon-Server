package com.microthon.notification.scheduler;

import com.microthon.notification.service.EmailNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class EmailRetryScheduler {

  private final EmailNotificationService emailNotificationService;

  /**
   * 1분마다 실패한 이메일 발송 기록 확인
   *
   * 최초 발송 실패 후 10분이 지난 이메일만 재시도한다.
   * 재시도 횟수는 최대 1회로 제한한다.
   */
  @Scheduled(
    initialDelayString = "${microthon.email.retry.initial-delay:60s}",
    fixedDelayString = "${microthon.email.retry.fixed-delay:60s}"
  )
  public void retryFailedEmails() {
    log.debug("이메일 재시도 대상 확인 시작");

    emailNotificationService.retryDueEmails();
  }
}
