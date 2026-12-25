package com.microthon.auth.service;

import com.microthon.auth.entity.LoginSession;
import com.microthon.auth.repository.LoginSessionRepository;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 로그인 상태 관리 */
@Service
@Transactional
@RequiredArgsConstructor
public class LoginSessionService {

  private final LoginSessionRepository loginSessionRepository;

  /** 로그인 상태를 만들고 토큰 원문을 돌려줌. DB에는 해시만 저장 */
  public String create(Long userId, boolean keepLoggedIn, String userAgent, LocalDateTime now) {
    String token = SecureTokens.generate();
    loginSessionRepository.save(
        LoginSession.create(userId, SecureTokens.hash(token), keepLoggedIn, userAgent, now));
    return token;
  }
}
