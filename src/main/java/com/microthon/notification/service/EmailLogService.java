package com.microthon.notification.service;

import com.microthon.notification.entity.EmailLog;
import com.microthon.notification.enums.NotificationType;
import com.microthon.notification.repository.EmailLogRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

// 이메일 발송 기록 관리 서비스
@Service
@RequiredArgsConstructor
public class EmailLogService {

  private final EmailLogRepository emailLogRepository;
  private final Clock clock;

  // 자동 재시도에서 제외할 알림 유형
  private static final Set<NotificationType> NON_RETRYABLE_TYPES =
      Set.of(NotificationType.SIGNUP_CODE, NotificationType.PASSWORD_RESET);

  private final ObjectMapper objectMapper;

  // 새로운 이메일 발송 기록 생성
  @Transactional
  public Optional<EmailLog> createIfAbsent(
      Long recipientUserId,
      String recipientEmail,
      NotificationType type,
      Long contestId,
      String dedupKey,
      Map<String, Object> templateParams) {

    if (emailLogRepository.existsByDedupKey(dedupKey)) {
      return Optional.empty();
    }

    try {
      // 인증 코드 및 비밀번호 재설정 토큰은 민감정보이므로 저장하지 않음
      String paramsJson =
          NON_RETRYABLE_TYPES.contains(type)
              ? null
              : objectMapper.writeValueAsString(templateParams);

      EmailLog emailLog =
          new EmailLog(
              recipientUserId,
              recipientEmail,
              type,
              contestId,
              dedupKey,
              paramsJson,
              LocalDateTime.now(clock));

      return Optional.of(emailLogRepository.saveAndFlush(emailLog));

    } catch (JacksonException e) {
      throw new IllegalStateException("이메일 재시도 데이터를 저장하지 못했습니다.", e);
    }
  }

  // 이메일 발송 성공 상태 저장
  @Transactional
  public void markSuccess(Long emailLogId) {
    EmailLog emailLog = findRequired(emailLogId);
    emailLog.markSuccess(LocalDateTime.now(clock));
  }

  // 이메일 발송 실패 상태 저장
  @Transactional
  public void markFailure(Long emailLogId) {
    EmailLog emailLog = findRequired(emailLogId);
    emailLog.markFailure(LocalDateTime.now(clock));
  }

  // 10분 이상 지난 최초 발송 실패 기록 조회
  // 인증 및 비밀번호 재설정 메일은 자동 재시도에서 제외
  @Transactional(readOnly = true)
  public List<EmailLog> findRetryTargets() {
    LocalDateTime cutoff = LocalDateTime.now(clock).minusMinutes(10);

    return emailLogRepository
        .findTop100BySucceededFalseAndRetryCountAndTypeNotInAndSentAtLessThanEqualOrderBySentAtAsc(
            0, NON_RETRYABLE_TYPES, cutoff);
  }

  /**
   * 재시도 대상을 잠근 후 재시도 횟수를 증가시킴
   *
   * <p>트랜잭션이 끝나면 retryCount = 1이 저장되므로 다른 서버가 같은 기록을 다시 가져갈 수 없음
   */
  @Transactional
  public Optional<EmailLog> claimRetry(Long emailLogId) {
    LocalDateTime cutoff = LocalDateTime.now(clock).minusMinutes(10);

    return emailLogRepository
        .findByIdForUpdate(emailLogId)
        .filter(log ->
            !log.isSucceeded()
                && log.getRetryCount() == 0
                && !NON_RETRYABLE_TYPES.contains(log.getType())
                && !log.getSentAt().isAfter(cutoff))
        .map(log -> {
          log.markRetryAttempt(LocalDateTime.now(clock));
          return log;
        });
  }

  // ID로 이메일 발송 기록 조회
  @Transactional(readOnly = true)
  public Optional<EmailLog> findById(Long emailLogId) {
    return emailLogRepository.findById(emailLogId);
  }

  private EmailLog findRequired(Long emailLogId) {
    return emailLogRepository
        .findById(emailLogId)
        .orElseThrow(() -> new IllegalArgumentException("이메일 발송 기록을 찾을 수 없습니다."));
  }
}
