package com.microthon.notification.service;

import com.microthon.notification.dto.EmailContent;
import com.microthon.notification.dto.NotificationRecipient;
import com.microthon.notification.dto.RetryEmailContent;
import com.microthon.notification.entity.EmailLog;
import com.microthon.notification.enums.NotificationType;
import com.microthon.notification.reader.NotificationRecipientReader;
import com.microthon.notification.reader.NotificationRetryContentProvider;
import com.microthon.notification.repository.EmailLogRepository;
import com.microthon.notification.util.EmailDedupKeyGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 이메일 생성 및 발송을 담당하는 서비스
 *
 * EmailTemplateService: 이메일 내용 생성
 * EmailSender: 실제 이메일 전송
 * EmailLogService: 발송 기록 관리
 */
@Service
@RequiredArgsConstructor
public class EmailNotificationService {

  private final EmailTemplateService emailTemplateService;
  private final EmailSender emailSender;
  private final EmailLogService emailLogService;
  private final EmailDedupKeyGenerator dedupKeyGenerator;
  private final NotificationRecipientReader recipientReader;

  // 재시도 콘텐츠 Provider는 공통-01 및 업무 패키지 연결 후 등록
  private final ObjectProvider<NotificationRetryContentProvider> retryContentProvider;

  // 회원가입 전 인증 코드 등 이메일 주소만으로 발송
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

  // 사용자 ID를 기준으로 이메일을 발송
  // 탈퇴한 사용자는 발송 대상에서 제외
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

    Optional<NotificationRecipient> optionalRecipient = recipientReader.findRecipient(userId);

    if (optionalRecipient.isEmpty()) {
      return;
    }

    NotificationRecipient recipient = optionalRecipient.get();

    if (recipient.withdrawn()) {
      return;
    }

    // 사용자 정보와 호출 측 템플릿 파라미터를 결합
    Map<String, Object> mergedParams = new java.util.HashMap<>(params);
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

  // 실제 이메일 발송 공통 처리
  private void send(
    Long recipientUserId,
    String recipientEmail,
    NotificationType type,
    Long contestId,
    String eventKey,
    Map<String, Object> params
  ) {
    validateRecipientEmail(recipientEmail);

    // 템플릿 생성 단계에서 필수 파라미터와 링크를 검증
    EmailContent content = emailTemplateService.create(type, params);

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
        dedupKey
      );
    } catch (DataIntegrityViolationException exception) {
      // 동시에 같은 알림이 생성되어 UNIQUE 제약에 걸린 경우
      return;
    }

    // 이미 발송했거나 다른 요청이 먼저 기록을 생성한 경우
    if (optionalLog.isEmpty()) {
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
    } catch (RuntimeException exception) {
      emailLogService.markFailure(emailLog.getId());
      // 발송 실패는 로그에 남기고 호출 측으로 전파하지 않음
      // 10분 뒤 재시도 대상이 됨
    }
  }

  // 10분 이상 지난 이메일 발송 실패 기록을 재시도
  // 공통-01 구현 전에는 외부 스케줄러에서 호출하지 않음
  public void retryDueEmails() {

    NotificationRetryContentProvider provider = retryContentProvider.getIfAvailable();

    // 원본 업무 데이터에서 템플릿 파라미터를 복구할 Provider가 없으면 재시도를 진행하지 않음
    if (provider == null) {
      return;
    }

    List<EmailLog> retryTargets = emailLogService.findRetryTargets();

    for (EmailLog target : retryTargets) {
      retryOne(target, provider);
    }
  }

  // 이메일 한 건을 재시도
  private void retryOne(EmailLog target, NotificationRetryContentProvider provider) {
    Optional<EmailLog> claimed = emailLogService.claimRetry(target.getId());

    if (claimed.isEmpty()) {
      return;
    }

    EmailLog emailLog = claimed.get();

    try {
      // 탈퇴 사용자는 재시도 시점에도 제외
      if (emailLog.getRecipientUserId() != null) {
        Optional<NotificationRecipient> recipient =
          recipientReader.findRecipient(
            emailLog.getRecipientUserId()
          );

        if (recipient.isEmpty() || recipient.get().withdrawn()) {
          return;
        }
      }

      Optional<RetryEmailContent> retryContent = provider.rebuild(emailLog);

      if (retryContent.isEmpty()) {
        return;
      }

      RetryEmailContent content = retryContent.get();

      EmailContent emailContent = emailTemplateService.create(
        emailLog.getType(),
        content.templateParams()
      );

      emailSender.send(
        content.recipientEmail(),
        emailContent.subject(),
        emailContent.html()
      );

      emailLogService.markSuccess(emailLog.getId());
    } catch (RuntimeException exception) {
      // retryCount는 이미 1이므로 추가 재시도하지 않음
      emailLogService.markFailure(emailLog.getId());
    }
  }

  // 수신 이메일 주소 기본 검증
  private void validateRecipientEmail(String email) {
    if (email == null
      || email.isBlank()
      || email.length() > 64
      || !email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
      throw new IllegalArgumentException("올바른 수신 이메일 주소가 아닙니다.");
    }
  }
}
