package com.microthon.auth.service;

import com.microthon.auth.dto.LoginRequest;
import com.microthon.global.error.BusinessException;
import com.microthon.user.provided.UserFacade;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 로그인 */
@Service
@RequiredArgsConstructor
public class LoginService {

  private final UserFacade userFacade;
  private final LoginSessionService loginSessionService;
  private final Clock clock;

  /** 실패 횟수가 저장되도록 되돌리지 않음 */
  @Transactional(noRollbackFor = BusinessException.class)
  public LoginResult login(LoginRequest request, String userAgent) {
    String email = request.email().strip().toLowerCase(Locale.ROOT);
    LocalDateTime now = LocalDateTime.now(clock);
    Long userId = userFacade.checkLogin(email, request.password(), now);
    String token = loginSessionService.create(userId, request.keepLoggedIn(), userAgent, now);
    return new LoginResult(userId, token);
  }
}
