package com.microthon.auth.entity;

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

/** 비밀번호 재설정 링크. 이메일당 하나만 유효 */
@Entity
@Table(
    name = "password_reset_token",
    uniqueConstraints =
        @UniqueConstraint(name = "uk_password_reset_token_token_hash", columnNames = "token_hash"),
    indexes = @Index(name = "idx_password_reset_token_email", columnList = "email"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PasswordResetToken {

  public static final Duration VALIDITY = Duration.ofMinutes(30);

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private Long userId;

  @Column(nullable = false, length = 64)
  private String email;

  /** 토큰 원문은 저장하지 않음 */
  @Column(nullable = false, length = 64)
  private String tokenHash;

  @Column(nullable = false)
  private LocalDateTime issuedAt;

  @Column(nullable = false)
  private LocalDateTime expiresAt;

  private LocalDateTime usedAt;

  /** 새 링크를 발급하면 true */
  @Column(nullable = false)
  private boolean invalidated;

  public static PasswordResetToken create(
      Long userId, String email, String tokenHash, LocalDateTime now) {
    PasswordResetToken token = new PasswordResetToken();
    token.userId = userId;
    token.email = email;
    token.tokenHash = tokenHash;
    token.issuedAt = now;
    token.expiresAt = now.plus(VALIDITY);
    return token;
  }

  public boolean isUsable(LocalDateTime now) {
    return usedAt == null && !invalidated && now.isBefore(expiresAt);
  }

  public void use(LocalDateTime now) {
    usedAt = now;
  }

  public void invalidate() {
    invalidated = true;
  }
}
