package com.microthon.feedback.entity;

import com.microthon.feedback.enums.FeedbackStatus;
import com.microthon.feedback.enums.FeedbackType;
import com.microthon.feedback.result.FinalReportResult;
import com.microthon.feedback.result.FinalReportResultConverter;
import com.microthon.feedback.result.PartFeedbackResult;
import com.microthon.feedback.result.PartFeedbackResultConverter;
import com.microthon.global.type.Part;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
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

/** 생성 요청 하나. 파트 하나의 중간 피드백이거나 팀의 최종 리포트 */
@Entity
@Table(
    name = "feedback",
    uniqueConstraints =
        @UniqueConstraint(
            name = "uk_feedback_team_id_request_key",
            columnNames = {"team_id", "request_key"}),
    indexes = {
      @Index(name = "idx_feedback_contest_id", columnList = "contest_id"),
      @Index(name = "idx_feedback_next_attempt_at", columnList = "next_attempt_at")
    })
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Feedback {

  /** 최종 리포트의 requestKey. 팀마다 하나만 저장됨 */
  public static final String FINAL_REQUEST_KEY = "FINAL";

  /** 첫 시도 1번 + 재시도 3번 */
  public static final int MAX_ATTEMPT_COUNT = 4;

  public static final Duration RETRY_INTERVAL = Duration.ofMinutes(5);

  /** 이 시간 안에 끝나지 않으면 멈춘 것으로 보고 다시 시도 */
  public static final Duration RUNNING_TIMEOUT = Duration.ofMinutes(10);

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private Long contestId;

  @Column(nullable = false)
  private Long teamId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 30)
  private FeedbackType type;

  /** 최종 리포트면 null */
  @Enumerated(EnumType.STRING)
  @Column(length = 30)
  private Part part;

  /** 팀의 같은 파트에서 몇 번째 요청인지. 실패한 요청도 번호를 차지함. 최종 리포트면 null */
  private Integer requestNo;

  /** 요청한 사용자. 최종 리포트면 null */
  private Long requestedBy;

  /**
   * 같은 요청이 두 번 저장되지 않게 막는 값. 예: MID-SERVER-1, FINAL
   *
   * <p>MySQL 유니크 키는 null끼리 중복으로 보지 않아 part와 requestNo 대신 사용
   */
  @Column(nullable = false, length = 50)
  private String requestKey;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 30)
  private FeedbackStatus status;

  /** 중간 피드백 결과 */
  @Convert(converter = PartFeedbackResultConverter.class)
  @Column(columnDefinition = "json")
  private PartFeedbackResult partResultJson;

  /** 최종 리포트 결과 */
  @Convert(converter = FinalReportResultConverter.class)
  @Column(columnDefinition = "json")
  private FinalReportResult finalResultJson;

  @Column(length = 50)
  private String model;

  @Column(nullable = false)
  private int attemptCount;

  @Column(nullable = false)
  private LocalDateTime requestedAt;

  private LocalDateTime generatedAt;

  /** 다음에 생성을 시도할 시각. 더 시도하지 않으면 null */
  private LocalDateTime nextAttemptAt;

  /**
   * 팀원이 요청한 중간 피드백 접수. 생성은 따로 실행
   *
   * @param requestNo 팀의 같은 파트에서 몇 번째 요청인지. 1부터 시작
   */
  public static Feedback createMid(
      Long contestId, Long teamId, Part part, int requestNo, Long requestedBy, LocalDateTime now) {
    String requestKey = "MID-" + part + "-" + requestNo;
    Feedback feedback = create(contestId, teamId, FeedbackType.MID, requestKey, now);
    feedback.part = part;
    feedback.requestNo = requestNo;
    feedback.requestedBy = requestedBy;
    return feedback;
  }

  /** 제출이 마감되면 최종 리포트 접수. 생성은 따로 실행 */
  public static Feedback createFinal(Long contestId, Long teamId, LocalDateTime now) {
    return create(contestId, teamId, FeedbackType.FINAL, FINAL_REQUEST_KEY, now);
  }

  private static Feedback create(
      Long contestId, Long teamId, FeedbackType type, String requestKey, LocalDateTime now) {
    Feedback feedback = new Feedback();
    feedback.contestId = contestId;
    feedback.teamId = teamId;
    feedback.type = type;
    feedback.requestKey = requestKey;
    feedback.status = FeedbackStatus.GENERATING;
    feedback.requestedAt = now;
    feedback.nextAttemptAt = now;
    return feedback;
  }

  public boolean isRunnable(LocalDateTime now) {
    return status == FeedbackStatus.GENERATING
        && nextAttemptAt != null
        && !nextAttemptAt.isAfter(now);
  }

  /**
   * 생성 시작. 끝날 때까지 다른 작업이 가져가지 못하게 다음 시각을 미룸
   *
   * @return 이번 시도 번호. 시작할 수 없으면 0. 시도를 모두 썼으면 실패로 바꾸고 0
   */
  public int start(LocalDateTime now) {
    if (!isRunnable(now)) {
      return 0;
    }
    if (attemptCount >= MAX_ATTEMPT_COUNT) {
      finish(FeedbackStatus.FAILED);
      return 0;
    }
    attemptCount++;
    nextAttemptAt = now.plus(RUNNING_TIMEOUT);
    return attemptCount;
  }

  /**
   * 중간 피드백 저장
   *
   * @return 저장했는지. 늦게 끝난 이전 시도면 false
   */
  public boolean completeMid(
      int attempt, PartFeedbackResult result, String model, LocalDateTime now) {
    if (!isCurrentAttempt(attempt)) {
      return false;
    }
    partResultJson = result;
    complete(model, now);
    return true;
  }

  /**
   * 최종 리포트 저장
   *
   * @return 저장했는지. 늦게 끝난 이전 시도면 false
   */
  public boolean completeFinal(
      int attempt, FinalReportResult result, String model, LocalDateTime now) {
    if (!isCurrentAttempt(attempt)) {
      return false;
    }
    finalResultJson = result;
    complete(model, now);
    return true;
  }

  /** 읽은 자료가 부족해 생성하지 않음 */
  public boolean completeWithoutData(int attempt) {
    if (!isCurrentAttempt(attempt)) {
      return false;
    }
    finish(FeedbackStatus.NO_DATA);
    return true;
  }

  /** 시도가 남아 있으면 5분 뒤 다시 시도하고, 모두 썼으면 실패로 변경 */
  public boolean fail(int attempt, LocalDateTime now) {
    if (!isCurrentAttempt(attempt)) {
      return false;
    }
    if (attemptCount >= MAX_ATTEMPT_COUNT) {
      finish(FeedbackStatus.FAILED);
    } else {
      nextAttemptAt = now.plus(RETRY_INTERVAL);
    }
    return true;
  }

  private void complete(String usedModel, LocalDateTime now) {
    model = usedModel;
    generatedAt = now;
    finish(FeedbackStatus.COMPLETED);
  }

  private void finish(FeedbackStatus finishedStatus) {
    status = finishedStatus;
    nextAttemptAt = null;
  }

  /** 다시 시작된 뒤 늦게 끝난 이전 시도인지 확인 */
  private boolean isCurrentAttempt(int attempt) {
    return status == FeedbackStatus.GENERATING && attemptCount == attempt;
  }
}
