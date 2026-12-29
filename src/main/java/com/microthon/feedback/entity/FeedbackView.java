package com.microthon.feedback.entity;

import com.microthon.global.type.Round;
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

/** 피드백·리포트를 처음 연 기록. 다시 열어도 바꾸지 않음 */
@Entity
@Table(
    name = "feedback_view",
    uniqueConstraints =
        @UniqueConstraint(
            name = "uk_feedback_view_user_id_contest_id_view_type",
            columnNames = {"user_id", "contest_id", "view_type"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FeedbackView {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private Long userId;

  @Column(nullable = false)
  private Long contestId;

  /** FINAL이면 최종 리포트 */
  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 30)
  private Round viewType;

  @Column(nullable = false)
  private LocalDateTime firstViewedAt;

  public static FeedbackView create(
      Long userId, Long contestId, Round viewType, LocalDateTime now) {
    FeedbackView view = new FeedbackView();
    view.userId = userId;
    view.contestId = contestId;
    view.viewType = viewType;
    view.firstViewedAt = now;
    return view;
  }
}
