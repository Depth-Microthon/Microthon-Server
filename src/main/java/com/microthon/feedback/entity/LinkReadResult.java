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

/** 피드백에 쓰는 링크와 읽은 결과. 요청할 때 저장하고, 읽은 내용은 저장하지 않음 */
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

  /** 요청할 때의 주소. 나중에 제출물을 수정해도 바뀌지 않음 */
  @Column(nullable = false, length = 500)
  private String url;

  /** 요청할 때의 이름. 이름 없이 낸 링크면 null */
  @Column(length = 30)
  private String name;

  /** 아직 읽지 않았으면 null */
  @Enumerated(EnumType.STRING)
  @Column(length = 30)
  private ReadStatus readStatus;

  /** 글은 글자 수, 이미지는 장 수. 읽지 못했으면 null */
  private Integer readLength;

  /** 아직 읽지 않았으면 null */
  private LocalDateTime readAt;

  public static LinkReadResult create(
      Long feedbackId, Long submissionLinkId, String url, String name) {
    LinkReadResult result = new LinkReadResult();
    result.feedbackId = feedbackId;
    result.submissionLinkId = submissionLinkId;
    result.url = url;
    result.name = name;
    return result;
  }

  /** 읽은 결과 기록. 생성을 다시 시도하면 마지막 결과로 바뀜 */
  public void recordRead(LinkContent content, LocalDateTime now) {
    readStatus = content.readStatus();
    readLength = content.readStatus() == ReadStatus.READ ? content.readLength() : null;
    readAt = now;
  }
}
