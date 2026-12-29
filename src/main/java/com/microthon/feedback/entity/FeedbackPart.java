package com.microthon.feedback.entity;

import com.microthon.feedback.enums.FeedbackPartStatus;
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
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 파트별 중간 피드백. 링크를 낸 파트만 있음 */
@Entity
@Table(
    name = "feedback_part",
    uniqueConstraints =
        @UniqueConstraint(
            name = "uk_feedback_part_feedback_id_part",
            columnNames = {"feedback_id", "part"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FeedbackPart {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private Long feedbackId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 30)
  private Part part;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 30)
  private FeedbackPartStatus status;

  /** 읽을 수 있는 링크가 없으면 null */
  @Convert(converter = PartFeedbackResultConverter.class)
  @Column(columnDefinition = "json")
  private PartFeedbackResult resultJson;

  public static FeedbackPart completed(Long feedbackId, Part part, PartFeedbackResult result) {
    return create(feedbackId, part, FeedbackPartStatus.COMPLETED, result);
  }

  public static FeedbackPart noReadableLink(Long feedbackId, Part part) {
    return create(feedbackId, part, FeedbackPartStatus.NO_READABLE_LINK, null);
  }

  private static FeedbackPart create(
      Long feedbackId, Part part, FeedbackPartStatus status, PartFeedbackResult result) {
    FeedbackPart feedbackPart = new FeedbackPart();
    feedbackPart.feedbackId = feedbackId;
    feedbackPart.part = part;
    feedbackPart.status = status;
    feedbackPart.resultJson = result;
    return feedbackPart;
  }
}
