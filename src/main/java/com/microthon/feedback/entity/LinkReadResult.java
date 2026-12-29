package com.microthon.feedback.entity;

import com.microthon.global.link.LinkContent;
import com.microthon.global.type.ReadStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 피드백을 만들 때 링크를 읽은 결과. 읽은 내용은 저장하지 않음 */
@Entity
@Table(
    name = "link_read_result",
    indexes = @Index(name = "idx_link_read_result_feedback_id", columnList = "feedback_id"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LinkReadResult {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private Long feedbackId;

  @Column(nullable = false)
  private Long submissionLinkId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 30)
  private ReadStatus readStatus;

  /** 글은 글자 수, 이미지는 장 수. 읽지 못했으면 null */
  private Integer readLength;

  @Column(nullable = false)
  private LocalDateTime readAt;

  public static LinkReadResult create(
      Long feedbackId, Long submissionLinkId, LinkContent content, LocalDateTime readAt) {
    LinkReadResult result = new LinkReadResult();
    result.feedbackId = feedbackId;
    result.submissionLinkId = submissionLinkId;
    result.readStatus = content.readStatus();
    result.readLength = content.readStatus() == ReadStatus.READ ? content.readLength() : null;
    result.readAt = readAt;
    return result;
  }
}
