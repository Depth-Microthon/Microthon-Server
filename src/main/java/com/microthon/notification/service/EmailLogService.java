package com.microthon.notification.service;

import com.microthon.notification.entity.EmailLog;
import com.microthon.notification.enums.NotificationType;
import com.microthon.notification.repository.EmailLogRepository;
import jakarta.validation.constraints.Email;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;


// 이메일 발송 기록 관리 서비스
@Service
@RequiredArgsConstructor
public class EmailLogService {

  private final EmailLogRepository emailLogRepository;

  // 새로운 이메일 발송 기록 생성
  @Transactional
  public Optional<EmailLog> createIfAbsent(
    Long recipientUserId,
    String recipientEmail,
    NotificationType type,
    Long contestId,
    String dedupKey
  ) {
    if (emailLogRepository.existsByDedupKey(dedupKey)) {
      return Optional.empty();
    }

    EmailLog emailLog = new EmailLog(
      recipientUserId,
      recipientEmail,
      type,
      contestId,
      dedupKey
    );

      // UNIQUE 충돌 예외는 이 메서드 밖으로 전달
      return Optional.of(emailLogRepository.saveAndFlush(emailLog));
  }

  // 이메일 발송 성공 상태 저장
  @Transactional
  public void markSuccess(Long emailLogId) {
    EmailLog emailLog = emailLogRepository.findById(emailLogId)
      .orElseThrow(() -> new IllegalArgumentException(
        "이메일 발송 기록을 찾을 수 없습니다."
      ));

    emailLog.markSuccess();
  }

  // 이메일 발송 실패 상태 저장
  @Transactional
  public void markFailure(Long emailLogId) {
    EmailLog emailLog = emailLogRepository.findById(emailLogId)
      .orElseThrow(() -> new IllegalArgumentException(
        "이메일 발송 기록을 찾을 수 없습니다."
      ));

    emailLog.markFailure();
  }

  // 10분 이상 지난 최초 발송 실패 기록을 조회
  @Transactional(readOnly = true)
  public List<EmailLog> findRetryTargets() {
    return emailLogRepository
      .findTop100BySucceededFalseAndRetryCountAndSentAtLessThanEqualOrderBySentAtAsc(
        0,
        LocalDateTime.now().minusMinutes(10)
      );
  }

  /**
   * 재시도 대상을 잠근 후 재시도 횟수를 증가시킴
   *
   * 트랜잭션이 끝나면 retryCount = 1이 저장되므로 다른 서버가 같은 기록을 다시 가져갈 수 없음
   */
  @Transactional
  public Optional<EmailLog> claimRetry(Long emailLogId) {
    return emailLogRepository.findByIdForUpdate(emailLogId)
      .filter(log ->
        !log.isSucceeded()
          && log.getRetryCount() == 0
          && !log.getSentAt().isAfter(
            LocalDateTime.now().minusMinutes(10)
        )
      )
      .map(log -> {
        log.markRetryAttempt();
        return log;
      });
  }

  // ID로 이메일 발송 기록 조회
  @Transactional(readOnly = true)
  public Optional<EmailLog> findById(Long emailLogId) {
    return emailLogRepository.findById(emailLogId);
  }
}
