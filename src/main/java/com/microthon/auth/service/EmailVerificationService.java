package com.microthon.auth.service;

import com.microthon.auth.dto.EmailVerificationConfirmResponse;
import com.microthon.auth.dto.EmailVerificationResponse;
import com.microthon.auth.entity.EmailVerification;
import com.microthon.auth.entity.MailPurpose;
import com.microthon.auth.error.AuthErrorCode;
import com.microthon.auth.repository.EmailVerificationRepository;
import com.microthon.global.error.BusinessException;
import com.microthon.user.error.UserErrorCode;
import com.microthon.user.provided.UserReader;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 회원가입 이메일 인증 */
@Service
@RequiredArgsConstructor
public class EmailVerificationService {

  private static final int CODE_BOUND = 1_000_000;
  private static final SecureRandom RANDOM = new SecureRandom();

  private final EmailVerificationRepository emailVerificationRepository;
  private final MailQuotaService mailQuotaService;
  private final AuthMailSender authMailSender;
  private final UserReader userReader;
  private final Clock clock;

  /** 메일 발송에 실패하면 모두 취소되어 발송 횟수도 늘지 않음 */
  @Transactional
  public EmailVerificationResponse sendCode(String rawEmail) {
    String email = rawEmail.strip().toLowerCase(Locale.ROOT);
    checkSignupAvailable(email);

    LocalDateTime now = LocalDateTime.now(clock);
    LocalDateTime resendAvailableAt = mailQuotaService.addSend(email, MailPurpose.SIGNUP_CODE, now);

    emailVerificationRepository
        .findByEmailAndInvalidatedFalse(email)
        .forEach(EmailVerification::invalidate);
    String code = "%06d".formatted(RANDOM.nextInt(CODE_BOUND));
    emailVerificationRepository.save(EmailVerification.create(email, code, now));

    authMailSender.sendSignupCode(email, code);
    return new EmailVerificationResponse(resendAvailableAt);
  }

  /** 틀린 횟수는 오류가 나도 저장해야 하므로 되돌리지 않음 */
  @Transactional(noRollbackFor = BusinessException.class)
  public EmailVerificationConfirmResponse confirmCode(String rawEmail, String code) {
    String email = rawEmail.strip().toLowerCase(Locale.ROOT);
    LocalDateTime now = LocalDateTime.now(clock);
    EmailVerification verification =
        emailVerificationRepository
            .findFirstByEmailAndInvalidatedFalseOrderByIdDesc(email)
            .filter(found -> !found.isExpired(now))
            .orElseThrow(() -> new BusinessException(AuthErrorCode.CODE_UNAVAILABLE));

    if (!verification.matches(code)) {
      verification.addFailure();
      throw new BusinessException(
          verification.isInvalidated()
              ? AuthErrorCode.CODE_UNAVAILABLE
              : AuthErrorCode.CODE_MISMATCH);
    }
    verification.verify(now);
    return new EmailVerificationConfirmResponse(verification.getVerifiedExpiresAt());
  }

  private void checkSignupAvailable(String email) {
    userReader
        .findByEmail(email)
        .ifPresent(user -> {
          throw new BusinessException(
              user.active() ? UserErrorCode.EMAIL_DUPLICATED : AuthErrorCode.REJOIN_RESTRICTED);
        });
  }
}
