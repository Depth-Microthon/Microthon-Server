package com.microthon.contest.entity;

import com.microthon.contest.provided.ContestStatus;
import com.microthon.contest.provided.Division;
import com.microthon.contest.provided.OutputType;
import com.microthon.contest.provided.Visibility;
import com.microthon.global.entity.BaseTimeEntity;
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

/** 대회. 작성 중에는 비어 있는 항목이 있고, 게시할 때 필수 항목을 모두 검사 */
@Entity
@Table(
    name = "contest",
    uniqueConstraints =
        @UniqueConstraint(name = "uk_contest_invite_code", columnNames = "invite_code"),
    indexes = @Index(name = "idx_contest_host_id", columnList = "host_id"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Contest extends BaseTimeEntity {

  private static final int DEFAULT_TEAM_MIN_SIZE = 2;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private Long hostId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 30)
  private ContestStatus status;

  /** 직접 만들기면 null */
  @Enumerated(EnumType.STRING)
  @Column(length = 30)
  private TemplateType templateType;

  @Column(length = 50)
  private String name;

  @Column(length = 50)
  private String topic;

  @Enumerated(EnumType.STRING)
  @Column(length = 30)
  private TopicCategory topicCategory;

  @Enumerated(EnumType.STRING)
  @Column(length = 30)
  private OutputType outputType;

  /** 최대 1,000자 */
  @Column(columnDefinition = "TEXT")
  private String intro;

  @Column(length = 500)
  private String submissionNotice;

  @Enumerated(EnumType.STRING)
  @Column(length = 30)
  private Division division;

  private Integer maxParticipants;

  private Integer teamMaxSize;

  private Integer teamMinSize;

  @Enumerated(EnumType.STRING)
  @Column(length = 30)
  private Visibility visibility;

  /** 공개 범위가 초대 코드일 때 게시하면서 생성 */
  @Column(columnDefinition = "CHAR(6)")
  private String inviteCode;

  /** true면 게시하는 순간 모집 시작 */
  @Column(nullable = false)
  private boolean startOnPublish;

  private LocalDateTime recruitStartAt;

  /** 모집 마감이자 대회 시작 */
  private LocalDateTime recruitEndAt;

  /** 중간 점검 횟수. 0~2 */
  @Column(nullable = false)
  private int midCheckCount;

  @Column(name = "mid_check1_end_at")
  private LocalDateTime midCheck1EndAt;

  @Column(name = "mid_check2_end_at")
  private LocalDateTime midCheck2EndAt;

  private LocalDateTime submitEndAt;

  private LocalDateTime resultAnnounceAt;

  /** 신청 인원. 모집 마감 처리 뒤에는 바뀌지 않음 */
  @Column(nullable = false)
  private int applicantCount;

  private LocalDateTime publishedAt;

  /** 게시한 뒤 마지막으로 수정한 시각 */
  private LocalDateTime lastEditedAt;

  @Enumerated(EnumType.STRING)
  @Column(length = 30)
  private ContestCancelType cancelType;

  @Column(length = 200)
  private String cancelReason;

  private LocalDateTime canceledAt;

  /**
   * 준비 중인 대회 생성
   *
   * @param templateType 직접 만들기면 null
   */
  public static Contest createDraft(Long hostId, TemplateType templateType) {
    Contest contest = new Contest();
    contest.hostId = hostId;
    contest.templateType = templateType;
    contest.status = ContestStatus.DRAFT;
    contest.teamMinSize = DEFAULT_TEAM_MIN_SIZE;
    return contest;
  }
}
