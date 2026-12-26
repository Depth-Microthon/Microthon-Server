package com.microthon.auth.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.Duration;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 회원가입 인증 코드 */
@Entity
@Table(
    name = "email_verification",
    indexes = @Index(name = "idx_email_verification_email", columnList = "email"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EmailVerification {

  /** 코드를 입력할 수 있는 시간 */
  public static final Duration CODE_VALIDITY = Duration.ofMinutes(5);

  /** 인증한 뒤 가입할 수 있는 시간 */
  public static final Duration VERIFIED_VALIDITY = Duration.ofMinutes(30);

  /** 이만큼 틀리면 코드를 쓸 수 없음 */
  private static final int MAX_FAILED_COUNT = 5;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 64)
  private String email;

  @Column(nullable = false, columnDefinition = "char(6)")
  private String code;

  @Column(nullable = false)
  private LocalDateTime issuedAt;

  @Column(nullable = false)
  private LocalDateTime expiresAt;

  @Column(nullable = false)
  private int failedCount;

  /** 다시 보내거나 5번 틀리면 true */
  @Column(nullable = false)
  private boolean invalidated;

  private LocalDateTime verifiedAt;

  /** 인증 완료 후 가입할 수 있는 기한 */
  private LocalDateTime verifiedExpiresAt;

  public static EmailVerification create(String email, String code, LocalDateTime now) {
    EmailVerification verification = new EmailVerification();
    verification.email = email;
    verification.code = code;
    verification.issuedAt = now;
    verification.expiresAt = now.plus(CODE_VALIDITY);
    return verification;
  }

  /** 더 이상 쓸 수 없게 함 */
  public void invalidate() {
    invalidated = true;
  }

  public boolean isExpired(LocalDateTime now) {
    return !now.isBefore(expiresAt);
  }

  public boolean matches(String inputCode) {
    return code.equals(inputCode);
  }

  public void addFailure() {
    failedCount++;
    if (failedCount >= MAX_FAILED_COUNT) {
      invalidate();
    }
  }

  public void verify(LocalDateTime now) {
    verifiedAt = now;
    verifiedExpiresAt = now.plus(VERIFIED_VALIDITY);
  }

  /** 인증을 마쳤고 가입 기한이 남았는지 확인 */
  public boolean isSignupAvailable(LocalDateTime now) {
    return verifiedExpiresAt != null && now.isBefore(verifiedExpiresAt);
  }
}
