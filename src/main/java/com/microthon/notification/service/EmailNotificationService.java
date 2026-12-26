
package com.microthon.notification.service;

import com.microthon.notification.dto.EmailContent;
import com.microthon.notification.dto.NotificationRecipient;
import com.microthon.notification.dto.RetryEmailContent;
import com.microthon.notification.entity.EmailLog;
import com.microthon.notification.enums.NotificationType;
import com.microthon.notification.reader.NotificationRecipientReader;
import com.microthon.notification.reader.NotificationRetryContentProvider;
import com.microthon.notification.util.EmailDedupKeyGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 이메일 생성 및 발송을 담당하는 서비스
 *
 * EmailTemplateService : 이메일 내용 생성
 * EmailSender          : 실제 이메일 전송
 * EmailLogService      : 발송 기록 및 재시도 관리
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailNotificationService {

  private final EmailTemplateService emailTemplateService;
  private final EmailSender emailSender;
  private final EmailLogService emailLogService;
  private final EmailDedupKeyGenerator dedupKeyGenerator;
  private final NotificationRecipientReader recipientReader;

  // 재시도 콘텐츠 Provider는 실제 구현체가 등록된 경우에만 사용
  private final ObjectProvider<NotificationRetryContentProvider>
    retryContentProvider;

  /**
   * 사용자 ID 없이 이메일 주소로 직접 발송한다.
   *
   * 회원가입 인증 코드 등 사용자 계정 생성 전 알림에 사용한다.
   */
  public void sendToEmail(
    String recipientEmail,
    NotificationType type,
    Long contestId,
    String eventKey,
    Map<String, Object> params
  ) {
    send(
      null,
      recipientEmail,
      type,
      contestId,
      eventKey,
      params
    );
  }

  /**
   * 사용자 ID를 기준으로 이메일을 발송한다.
   *
   * 존재하지 않는 사용자 또는 탈퇴한 사용자는 발송하지 않는다.
   */
  public void sendToUser(
    Long userId,
    NotificationType type,
    Long contestId,
    String eventKey,
    Map<String, Object> params
  ) {
    if (userId == null) {
      throw new IllegalArgumentException("사용자 ID는 필수입니다.");
    }

    Optional<NotificationRecipient> optionalRecipient =
      recipientReader.findRecipient(userId);

    if (optionalRecipient.isEmpty()) {
      log.debug("이메일 수신자를 찾을 수 없습니다. userId={}", userId);
      return;
    }

    NotificationRecipient recipient = optionalRecipient.get();

    if (recipient.withdrawn()) {
      log.debug("탈퇴한 사용자는 이메일 발송 대상에서 제외합니다. userId={}",
        userId);
      return;
    }

    if (params == null) {
      throw new IllegalArgumentException("이메일 파라미터는 필수입니다.");
    }

    // 수신자 정보와 호출 측 파라미터 결합
    Map<String, Object> mergedParams = new HashMap<>(params);
    mergedParams.put("nickname", recipient.nickname());

    send(
      recipient.userId(),
      recipient.email(),
      type,
      contestId,
      eventKey,
      mergedParams
    );
  }

  /**
   * 실제 이메일 발송 공통 처리
   */
  private void send(
    Long recipientUserId,
    String recipientEmail,
    NotificationType type,
    Long contestId,
    String eventKey,
    Map<String, Object> params
  ) {
    validateRecipientEmail(recipientEmail);
    validateSendArguments(type, eventKey, params);

    // 템플릿 생성 단계에서 필수 파라미터 및 링크 검증
    EmailContent content = emailTemplateService.create(type, params);

    // 동일 이벤트 중복 발송 방지 키 생성
    String dedupKey = dedupKeyGenerator.generate(
      type,
      recipientUserId,
      recipientEmail,
      contestId,
      eventKey
    );

    Optional<EmailLog> optionalLog;

    try {
      optionalLog = emailLogService.createIfAbsent(
        recipientUserId,
        recipientEmail,
        type,
        contestId,
        dedupKey,
        params
      );
    } catch (DataIntegrityViolationException exception) {
      // 동시에 동일한 알림이 요청되어 UNIQUE 제약에 걸린 경우
      log.debug("중복 이메일 발송 요청을 차단했습니다. dedupKey={}",
        dedupKey);
      return;
    }

    // 이미 발송 기록이 존재하는 경우
    if (optionalLog.isEmpty()) {
      log.debug("이미 처리된 이메일 발송 요청입니다. dedupKey={}",
        dedupKey);
      return;
    }

    EmailLog emailLog = optionalLog.get();

    try {
      emailSender.send(
        recipientEmail,
        content.subject(),
        content.html()
      );

      emailLogService.markSuccess(emailLog.getId());

      log.info(
        "이메일 발송 성공. type={}, recipient={}",
        type,
        recipientEmail
      );

    } catch (RuntimeException exception) {
      emailLogService.markFailure(emailLog.getId());

      log.error(
        "이메일 발송 실패. type={}, recipient={}, reason={}",
        type,
        recipientEmail,
        exception.getMessage(),
        exception
      );

      // 발송 실패는 기록하고 호출 측으로 전파하지 않는다.
      // 10분 경과 후 재시도 스케줄러가 처리한다.
    }
  }

  /**
   * 실패한 이메일 발송 기록을 재시도한다.
   *
   * 재시도 콘텐츠 Provider가 등록되지 않은 경우 실행하지 않는다.
   */
  public void retryDueEmails() {
    NotificationRetryContentProvider provider =
      retryContentProvider.getIfAvailable();

    if (provider == null) {
      log.debug("재시도 콘텐츠 Provider가 등록되지 않았습니다.");
      return;
    }

    List<EmailLog> retryTargets =
      emailLogService.findRetryTargets();

    if (retryTargets.isEmpty()) {
      return;
    }

    log.info("이메일 재시도 대상 {}건을 확인했습니다.",
      retryTargets.size());

    for (EmailLog target : retryTargets) {
      retryOne(target, provider);
    }
  }

  /**
   * 이메일 한 건을 재시도한다.
   */
  private void retryOne(
    EmailLog target,
    NotificationRetryContentProvider provider
  ) {
    // 동시 재시도 방지를 위한 잠금 및 재시도 횟수 선점
    Optional<EmailLog> claimed =
      emailLogService.claimRetry(target.getId());

    if (claimed.isEmpty()) {
      return;
    }

    EmailLog emailLog = claimed.get();

    try {
      // 재시도 시점에도 탈퇴 사용자 여부 확인
      if (emailLog.getRecipientUserId() != null) {
        Optional<NotificationRecipient> recipient =
          recipientReader.findRecipient(
            emailLog.getRecipientUserId()
          );

        if (recipient.isEmpty() || recipient.get().withdrawn()) {
          log.info(
            "탈퇴했거나 존재하지 않는 사용자의 재시도를 중단합니다. userId={}",
            emailLog.getRecipientUserId()
          );
          return;
        }
      }

      // 원본 업무 데이터에서 재시도용 콘텐츠 복구
      Optional<RetryEmailContent> retryContent =
        provider.rebuild(emailLog);

      if (retryContent.isEmpty()) {
        log.warn(
          "이메일 재시도에 필요한 데이터를 복구하지 못했습니다. emailLogId={}",
          emailLog.getId()
        );
        return;
      }

      RetryEmailContent content = retryContent.get();

      validateRecipientEmail(content.recipientEmail());

      EmailContent emailContent =
        emailTemplateService.create(
          emailLog.getType(),
          content.templateParams()
        );

      emailSender.send(
        content.recipientEmail(),
        emailContent.subject(),
        emailContent.html()
      );

      emailLogService.markSuccess(emailLog.getId());

      log.info(
        "이메일 재시도 성공. emailLogId={}, type={}",
        emailLog.getId(),
        emailLog.getType()
      );

    } catch (RuntimeException exception) {
      // 재시도 횟수는 이미 1회 증가했으므로 추가 재시도하지 않는다.
      emailLogService.markFailure(emailLog.getId());

      log.error(
        "이메일 재시도 실패. emailLogId={}, reason={}",
        emailLog.getId(),
        exception.getMessage(),
        exception
      );
    }
  }

  /**
   * 이메일 발송 요청의 공통 파라미터 검증
   */
  private void validateSendArguments(
    NotificationType type,
    String eventKey,
    Map<String, Object> params
  ) {
    if (type == null) {
      throw new IllegalArgumentException("알림 유형은 필수입니다.");
    }

    if (eventKey == null || eventKey.isBlank()) {
      throw new IllegalArgumentException("eventKey는 필수입니다.");
    }

    if (params == null) {
      throw new IllegalArgumentException("이메일 파라미터는 필수입니다.");
    }
  }

  /**
   * 수신 이메일 주소 기본 검증
   */
  private void validateRecipientEmail(String email) {
    if (email == null
      || email.isBlank()
      || email.length() > 64
      || !email.matches(
      "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    )) {
      throw new IllegalArgumentException(
        "올바른 수신 이메일 주소가 아닙니다."
      );
    }
  }
}
