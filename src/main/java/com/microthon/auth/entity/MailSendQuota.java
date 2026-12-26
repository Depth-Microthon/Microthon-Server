package com.microthon.auth.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 이메일·용도·날짜별 메일 발송 횟수 */
@Entity
@Table(
    name = "mail_send_quota",
    uniqueConstraints =
        @UniqueConstraint(
            name = "uk_mail_send_quota_email_purpose_send_date",
            columnNames = {"email", "purpose", "send_date"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MailSendQuota {
  /** 하루에 보낼 수 있는 횟수 */
  public static final int DAILY_LIMIT = 5;

  /** 다시 보낼 수 있을 때까지의 시간 */
  public static final Duration RESEND_INTERVAL = Duration.ofSeconds(60);

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 64)
  private String email;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 30)
  private MailPurpose purpose;

  @Column(nullable = false)
  private LocalDate sendDate;

  @Column(nullable = false)
  private int sendCount;

  @Column(nullable = false)
  private LocalDateTime lastSentAt;

  /** 그날 첫 메일을 보냈을 때 생성 */
  public static MailSendQuota create(String email, MailPurpose purpose, LocalDateTime sentAt) {
    MailSendQuota quota = new MailSendQuota();
    quota.email = email;
    quota.purpose = purpose;
    quota.sendDate = sentAt.toLocalDate();
    quota.sendCount = 1;
    quota.lastSentAt = sentAt;
    return quota;
  }

  public LocalDateTime getResendAvailableAt() {
    return lastSentAt.plus(RESEND_INTERVAL);
  }

  public boolean isLimitReached() {
    return sendCount >= DAILY_LIMIT;
  }

  public void addSend(LocalDateTime sentAt) {
    sendCount++;
    lastSentAt = sentAt;
  }
}
