package com.microthon.auth.service;

import com.microthon.auth.entity.LoginSession;
import com.microthon.auth.repository.LoginSessionRepository;
import com.microthon.global.security.LoginUser;
import com.microthon.global.security.LoginUserResolver;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 로그인 상태 관리 */
@Service
@Transactional
@RequiredArgsConstructor
public class LoginSessionService implements LoginUserResolver {

  private final LoginSessionRepository loginSessionRepository;
  private final Clock clock;

  /** 로그인 상태를 만들고 토큰 원문을 돌려줌. DB에는 해시만 저장 */
  public String create(Long userId, boolean keepLoggedIn, String userAgent, LocalDateTime now) {
    String token = SecureTokens.generate();
    loginSessionRepository.save(
        LoginSession.create(userId, SecureTokens.hash(token), keepLoggedIn, userAgent, now));
    return token;
  }

  @Override
  public Optional<LoginUser> resolve(String token) {
    LocalDateTime now = LocalDateTime.now(clock);
    Optional<LoginSession> session = findActive(token, now);
    session.ifPresent(found -> found.access(now));
    return session.map(found -> new LoginUser(found.getUserId()));
  }

  /** 요청한 기기만 로그아웃 */
  public void logout(String token) {
    LocalDateTime now = LocalDateTime.now(clock);
    findActive(token, now).ifPresent(session -> session.revoke(now));
  }

  /** 모든 기기에서 로그아웃 */
  public void logoutAll(Long userId) {
    LocalDateTime now = LocalDateTime.now(clock);
    loginSessionRepository
        .findByUserIdAndRevokedAtIsNull(userId)
        .forEach(session -> session.revoke(now));
  }

  private Optional<LoginSession> findActive(String token, LocalDateTime now) {
    return loginSessionRepository
        .findByTokenHash(SecureTokens.hash(token))
        .filter(session -> session.isActive(now));
  }
}
