package com.microthon.auth.service;

import com.microthon.auth.dto.SignupRequest;
import com.microthon.auth.entity.EmailVerification;
import com.microthon.auth.error.AuthErrorCode;
import com.microthon.auth.repository.EmailVerificationRepository;
import com.microthon.global.error.BusinessException;
import com.microthon.user.provided.UserFacade;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 회원가입 */
@Service
@RequiredArgsConstructor
public class SignupService {

  private final EmailVerificationRepository emailVerificationRepository;
  private final LoginSessionService loginSessionService;
  private final UserFacade userFacade;
  private final PasswordEncoder passwordEncoder;
  private final Clock clock;

  /** 계정을 만들고 바로 로그인 */
  @Transactional
  public LoginResult signup(SignupRequest request, String userAgent) {
    String email = request.email().strip().toLowerCase(Locale.ROOT);
    LocalDateTime now = LocalDateTime.now(clock);
    EmailVerification verification =
        emailVerificationRepository
            .findFirstByEmailAndInvalidatedFalseOrderByIdDesc(email)
            .filter(found -> found.isSignupAvailable(now))
            .orElseThrow(() -> new BusinessException(AuthErrorCode.EMAIL_NOT_VERIFIED));
    verification.invalidate();

    Long userId =
        userFacade.createUser(
            email,
            passwordEncoder.encode(request.password()),
            request.agreements().marketing(),
            now);
    return new LoginResult(userId, loginSessionService.create(userId, false, userAgent, now));
  }
}
