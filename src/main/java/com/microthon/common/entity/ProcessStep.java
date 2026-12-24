package com.microthon.common.entity;

import com.microthon.common.provided.ProcessType;
import com.microthon.common.provided.StepStatus;
import com.microthon.global.type.Round;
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
import java.time.Duration;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 처리 단계 기록 */
@Entity
@Table(
    name = "process_step",
    uniqueConstraints =
        @UniqueConstraint(
            name = "uk_process_step_process_type_contest_id_round_step_no",
            columnNames = {"process_type", "contest_id", "round", "step_no"}),
    indexes = {
      @Index(name = "idx_process_step_contest_id", columnList = "contest_id"),
      @Index(name = "idx_process_step_status_scheduled_at", columnList = "status, scheduled_at")
    })
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProcessStep {

  /** 첫 시도 1번 + 재시도 3번 */
  public static final int MAX_ATTEMPT_COUNT = 4;

  public static final Duration RETRY_INTERVAL = Duration.ofMinutes(5);

  /** 이 시간을 넘긴 RUNNING은 멈춘 것으로 봄 */
  public static final Duration RUNNING_TIMEOUT = Duration.ofMinutes(10);

  private static final int ERROR_MESSAGE_LENGTH = 500;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 30)
  private ProcessType processType;

  @Column(nullable = false)
  private Long contestId;

  @Enumerated(EnumType.STRING)
  @Column(length = 30)
  private Round round;

  @Column(nullable = false)
  private int stepNo;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 30)
  private StepStatus status;

  @Column(nullable = false)
  private LocalDateTime scheduledAt;

  @Column(nullable = false)
  private int attemptCount;

  private LocalDateTime lastAttemptAt;

  @Column(length = ERROR_MESSAGE_LENGTH)
  private String errorMessage;

  public static ProcessStep create(
      ProcessType processType, Long contestId, Round round, int stepNo, LocalDateTime scheduledAt) {
    ProcessStep step = new ProcessStep();
    step.processType = processType;
    step.contestId = contestId;
    step.round = round;
    step.stepNo = stepNo;
    step.status = StepStatus.PENDING;
    step.scheduledAt = scheduledAt;
    return step;
  }

  /** 아직 실행하지 않았거나 실패한 단계 */
  public boolean isWaiting() {
    return status == StepStatus.PENDING || status == StepStatus.FAILED;
  }

  /** 재시도까지 모두 실패한 단계 */
  public boolean isExhausted() {
    return status == StepStatus.FAILED && attemptCount >= MAX_ATTEMPT_COUNT;
  }

  /** 마지막 시도에서 멈춘 단계 */
  public boolean isAbandoned(LocalDateTime now) {
    return isStuck(now) && attemptCount >= MAX_ATTEMPT_COUNT;
  }

  public boolean isRunnable(LocalDateTime now) {
    return switch (status) {
      case PENDING -> !scheduledAt.isAfter(now);
      case FAILED ->
          attemptCount < MAX_ATTEMPT_COUNT && !lastAttemptAt.plus(RETRY_INTERVAL).isAfter(now);
      case RUNNING -> attemptCount < MAX_ATTEMPT_COUNT && isStuck(now);
      case DONE, CANCELED -> false;
    };
  }

  public void start(LocalDateTime now) {
    status = StepStatus.RUNNING;
    attemptCount++;
    lastAttemptAt = now;
    errorMessage = null;
  }

  /** 대회를 취소하는 단계는 자신도 CANCELED가 되므로 DONE으로 바꿈 */
  public void complete(int attempt) {
    if (isAttempt(attempt) && (status == StepStatus.RUNNING || status == StepStatus.CANCELED)) {
      status = StepStatus.DONE;
    }
  }

  /** 실행 중에 취소되었으면 CANCELED 유지 */
  public void fail(int attempt, String message) {
    if (isAttempt(attempt) && status == StepStatus.RUNNING) {
      status = StepStatus.FAILED;
      errorMessage = truncate(message);
    }
  }

  public void cancel() {
    if (status != StepStatus.DONE) {
      status = StepStatus.CANCELED;
    }
  }

  public void reschedule(LocalDateTime newScheduledAt) {
    reset();
    scheduledAt = newScheduledAt;
  }

  /** 처음부터 다시 시도 */
  public void reset() {
    status = StepStatus.PENDING;
    attemptCount = 0;
    errorMessage = null;
  }

  private boolean isStuck(LocalDateTime now) {
    return status == StepStatus.RUNNING && !lastAttemptAt.plus(RUNNING_TIMEOUT).isAfter(now);
  }

  /** 다시 시작된 뒤 늦게 끝난 이전 시도인지 확인 */
  private boolean isAttempt(int attempt) {
    return attemptCount == attempt;
  }

  private static String truncate(String message) {
    return message.codePointCount(0, message.length()) <= ERROR_MESSAGE_LENGTH
        ? message
        : message.substring(0, message.offsetByCodePoints(0, ERROR_MESSAGE_LENGTH));
  }
}
