package com.microthon.feedback.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
            name = "uk_feedback_view_user_id_feedback_id",
            columnNames = {"user_id", "feedback_id"}))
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

  @Column(nullable = false)
  private Long feedbackId;

  @Column(nullable = false)
  private LocalDateTime firstViewedAt;

  public static FeedbackView create(
      Long userId, Long contestId, Long feedbackId, LocalDateTime now) {
    FeedbackView view = new FeedbackView();
    view.userId = userId;
    view.contestId = contestId;
    view.feedbackId = feedbackId;
    view.firstViewedAt = now;
    return view;
  }
}
