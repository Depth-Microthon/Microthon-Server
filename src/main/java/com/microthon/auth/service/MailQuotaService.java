package com.microthon.auth.service;

import com.microthon.auth.entity.MailPurpose;
import com.microthon.auth.entity.MailSendQuota;
import com.microthon.auth.error.AuthErrorCode;
import com.microthon.auth.repository.MailSendQuotaRepository;
import com.microthon.global.error.BusinessException;
import java.time.LocalDateTime;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 메일 발송 횟수 제한 */
@Service
@Transactional
@RequiredArgsConstructor
public class MailQuotaService {

  private final MailSendQuotaRepository mailSendQuotaRepository;

  /** 보낼 수 있으면 횟수를 늘리고, 다시 보낼 수 있는 시각을 돌려줌 */
  public LocalDateTime addSend(String email, MailPurpose purpose, LocalDateTime now) {
    Optional<MailSendQuota> latest =
        mailSendQuotaRepository.findFirstByEmailAndPurposeOrderBySendDateDesc(email, purpose);
    if (latest.isPresent() && now.isBefore(latest.get().getResendAvailableAt())) {
      throw new BusinessException(AuthErrorCode.RESEND_TOO_SOON);
    }
    if (latest.isEmpty() || !latest.get().getSendDate().equals(now.toLocalDate())) {
      return createQuota(email, purpose, now).getResendAvailableAt();
    }
    MailSendQuota today = latest.get();
    if (today.isLimitReached()) {
      throw new BusinessException(AuthErrorCode.DAILY_LIMIT_REACHED);
    }
    today.addSend(now);
    return today.getResendAvailableAt();
  }

  /** 동시에 요청하면 하나만 성공 */
  private MailSendQuota createQuota(String email, MailPurpose purpose, LocalDateTime now) {
    try {
      return mailSendQuotaRepository.saveAndFlush(MailSendQuota.create(email, purpose, now));
    } catch (DataIntegrityViolationException | PessimisticLockingFailureException exception) {
      throw new BusinessException(AuthErrorCode.RESEND_TOO_SOON);
    }
  }
}
