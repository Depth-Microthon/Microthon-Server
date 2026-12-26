package com.microthon.auth.entity;

import com.microthon.global.entity.BaseCreatedTimeEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Duration;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.DynamicUpdate;

/** 기기별 로그인 상태 */
@Entity
@DynamicUpdate
@Table(
    name = "login_session",
    uniqueConstraints =
        @UniqueConstraint(name = "uk_login_session_token_hash", columnNames = "token_hash"),
    indexes = @Index(name = "idx_login_session_user_id", columnList = "user_id"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LoginSession extends BaseCreatedTimeEntity {

  /** 로그인 유지를 선택했을 때의 유효 기간 */
  public static final Duration KEEP_VALIDITY = Duration.ofDays(30);

  /** 로그인 유지를 선택하지 않았을 때의 유효 기간 , 서버는 브라우저 종료를 알 수 없어 1일로 임의 설정함. */
  public static final Duration DEFAULT_VALIDITY = Duration.ofDays(1);

  private static final int USER_AGENT_LENGTH = 255;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private Long userId;

  /** 토큰 원문은 저장하지 않음 */
  @Column(nullable = false, length = 64)
  private String tokenHash;

  @Column(nullable = false)
  private boolean keepLoggedIn;

  @Column(nullable = false)
  private LocalDateTime lastAccessedAt;

  @Column(nullable = false)
  private LocalDateTime expiresAt;

  @Column(length = USER_AGENT_LENGTH)
  private String userAgent;

  /** 로그아웃 등으로 만료 처리한 시각 */
  private LocalDateTime revokedAt;

  public static LoginSession create(
      Long userId, String tokenHash, boolean keepLoggedIn, String userAgent, LocalDateTime now) {
    LoginSession session = new LoginSession();
    session.userId = userId;
    session.tokenHash = tokenHash;
    session.keepLoggedIn = keepLoggedIn;
    session.lastAccessedAt = now;
    session.expiresAt = now.plus(keepLoggedIn ? KEEP_VALIDITY : DEFAULT_VALIDITY);
    session.userAgent = truncate(userAgent);
    return session;
  }

  public boolean isActive(LocalDateTime now) {
    return revokedAt == null && now.isBefore(expiresAt);
  }

  /** 접속 시각 기록. 로그인 유지면 만료 시각도 늘림 */
  public void access(LocalDateTime now) {
    lastAccessedAt = now;
    if (keepLoggedIn) {
      expiresAt = now.plus(KEEP_VALIDITY);
    }
  }

  public void revoke(LocalDateTime now) {
    revokedAt = now;
  }

  private static String truncate(String userAgent) {
    return userAgent == null || userAgent.length() <= USER_AGENT_LENGTH
        ? userAgent
        : userAgent.substring(0, USER_AGENT_LENGTH);
  }
}
