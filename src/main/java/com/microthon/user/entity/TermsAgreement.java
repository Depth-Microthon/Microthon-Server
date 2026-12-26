package com.microthon.user.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 약관 항목별 동의 내역 */
@Entity
@Table(
    name = "terms_agreement",
    uniqueConstraints =
        @UniqueConstraint(
            name = "uk_terms_agreement_user_id_terms_type",
            columnNames = {"user_id", "terms_type"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TermsAgreement {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private Long userId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 30)
  private TermsType termsType;

  @Column(nullable = false)
  private boolean agreed;

  /** 동의하거나 동의 여부를 바꾼 시각 */
  @Column(nullable = false)
  private LocalDateTime agreedAt;

  public static TermsAgreement create(
      Long userId, TermsType termsType, boolean agreed, LocalDateTime agreedAt) {
    TermsAgreement agreement = new TermsAgreement();
    agreement.userId = userId;
    agreement.termsType = termsType;
    agreement.agreed = agreed;
    agreement.agreedAt = agreedAt;
    return agreement;
  }

  public void changeAgreement(boolean agreed, LocalDateTime now) {
    this.agreed = agreed;
    this.agreedAt = now;
  }
}
