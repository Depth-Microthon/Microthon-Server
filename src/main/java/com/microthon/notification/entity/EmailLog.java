package com.microthon.notification.entity;

import com.microthon.notification.enums.NotificationType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(
    name = "email_log",
    uniqueConstraints = {
      @UniqueConstraint(name = "uk_email_log_dedup_key", columnNames = "dedup_key")
    },
    indexes = {
      @Index(name = "idx_email_log_retry", columnList = "succeeded, retry_count, sent_at")
    })
public class EmailLog {

  // 이메일 발송 기록 ID
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  // 수신자 ID, 회원가입 전 인증 코드 메일은 null
  @Column(name = "recipient_user_id")
  private Long recipientUserId;

  // 수신 이메일 주소
  @Column(name = "recipient_email", nullable = false, length = 64)
  private String recipientEmail;

  // 알림 종류
  @Enumerated(EnumType.STRING)
  @Column(name = "type", nullable = false, length = 30)
  private NotificationType type;

  // 대회 ID, 대회와 무관한 알림은 null
  @Column(name = "contest_id")
  private Long contestId;

  // 중복 발송 방지용 고유 키
  @Column(name = "dedup_key", nullable = false, length = 200)
  private String dedupKey;

  // 재시도 시 이메일 내용을 복원하기 위한 템플릿 파라미터
  @Column(name = "template_params_json", columnDefinition = "JSON")
  private String templateParamsJson;

  // 이메일 발송 시각 또는 마지막 발송 시도 시각
  @Column(name = "sent_at", nullable = false)
  private LocalDateTime sentAt;

  // 이메일 발송 성공 여부
  @Column(nullable = false)
  private boolean succeeded;

  // 이메일 재시도 횟수: 기본 0, 최대 1회
  @Column(name = "retry_count", nullable = false)
  private Integer retryCount = 0;

  // 최초 이메일 발송 기록 생성
  public EmailLog(
      Long recipientUserId,
      String recipientEmail,
      NotificationType type,
      Long contestId,
      String dedupKey,
      String templateParamsJson,
      LocalDateTime now) {

    this.recipientUserId = recipientUserId;
    this.recipientEmail = recipientEmail;
    this.type = type;
    this.contestId = contestId;
    this.dedupKey = dedupKey;
    this.templateParamsJson = templateParamsJson;
    this.sentAt = now;
    this.succeeded = false;
    this.retryCount = 0;
  }

  // 이메일 발송 성공 처리
  public void markSuccess(LocalDateTime now) {
    this.succeeded = true;
    this.sentAt = now;
  }

  // 이메일 발송 실패 처리
  public void markFailure(LocalDateTime now) {
    this.succeeded = false;
    this.sentAt = now;
  }

  // 재시도 시작 처리
  // 재시도 횟수를 먼저 증가시켜 동시에 여러 번 재시도되는 것을 방지
  public void markRetryAttempt(LocalDateTime now) {
    if (this.retryCount >= 1) {
      throw new IllegalStateException("이메일 재시도 횟수를 초과했습니다.");
    }

    this.retryCount++;
    this.sentAt = now;
  }
}
