package com.microthon.auth.service;

import com.microthon.auth.dto.PasswordResetCheckResponse;
import com.microthon.auth.entity.MailPurpose;
import com.microthon.auth.entity.PasswordResetToken;
import com.microthon.auth.error.AuthErrorCode;
import com.microthon.auth.repository.PasswordResetTokenRepository;
import com.microthon.global.error.BusinessException;
import com.microthon.user.provided.UserFacade;
import com.microthon.user.provided.UserReader;
import com.microthon.user.provided.UserSummary;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 비밀번호 재설정 */
@Service
@Transactional
@RequiredArgsConstructor
public class PasswordResetService {

  private final PasswordResetTokenRepository passwordResetTokenRepository;
  private final MailQuotaService mailQuotaService;
  private final LoginSessionService loginSessionService;
  private final AuthMailSender authMailSender;
  private final UserReader userReader;
  private final UserFacade userFacade;
  private final PasswordEncoder passwordEncoder;
  private final Clock clock;

  /** 가입 여부가 드러나지 않도록, 가입하지 않은 이메일도 똑같이 횟수를 세고 응답함 */
  public void sendMail(String rawEmail) {
    String email = rawEmail.strip().toLowerCase(Locale.ROOT);
    LocalDateTime now = LocalDateTime.now(clock);
    mailQuotaService.addSend(email, MailPurpose.PASSWORD_RESET, now);
    userReader
        .findByEmail(email)
        .filter(UserSummary::active)
        .ifPresent(user -> sendToken(user, now));
  }

  @Transactional(readOnly = true)
  public PasswordResetCheckResponse check(String token) {
    LocalDateTime now = LocalDateTime.now(clock);
    return passwordResetTokenRepository
        .findByTokenHash(SecureTokens.hash(token))
        .filter(found -> found.isUsable(now))
        .map(found -> new PasswordResetCheckResponse(true, found.getExpiresAt()))
        .orElseGet(() -> new PasswordResetCheckResponse(false, null));
  }

  /** 새 비밀번호를 저장하고 모든 기기에서 로그아웃 */
  public void reset(String token, String newPassword) {
    LocalDateTime now = LocalDateTime.now(clock);
    PasswordResetToken resetToken =
        passwordResetTokenRepository
            .findByTokenHashForUpdate(SecureTokens.hash(token))
            .filter(found -> found.isUsable(now))
            .orElseThrow(() -> new BusinessException(AuthErrorCode.RESET_LINK_UNAVAILABLE));
    resetToken.use(now);
    userFacade.resetPassword(resetToken.getUserId(), passwordEncoder.encode(newPassword), now);
    loginSessionService.logoutAll(resetToken.getUserId());
  }

  private void sendToken(UserSummary user, LocalDateTime now) {
    passwordResetTokenRepository
        .findByEmailAndInvalidatedFalse(user.email())
        .forEach(PasswordResetToken::invalidate);
    String token = SecureTokens.generate();
    passwordResetTokenRepository.save(
        PasswordResetToken.create(user.userId(), user.email(), SecureTokens.hash(token), now));
    authMailSender.sendPasswordReset(user.email(), token);
  }
}
