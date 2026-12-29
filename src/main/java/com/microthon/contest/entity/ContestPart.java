package com.microthon.contest.entity;

import com.microthon.global.type.Part;
import jakarta.persistence.Column;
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

/** 대회에서 모집하는 파트 */
@Entity
@Table(
    name = "contest_part",
    uniqueConstraints =
        @UniqueConstraint(
            name = "uk_contest_part_contest_id_part",
            columnNames = {"contest_id", "part"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ContestPart {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private Long contestId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 30)
  private Part part;

  /** 참고용 모집 인원. 정하지 않으면 null이고, 넘쳐도 신청을 막지 않음 */
  private Integer recruitCount;

  public static ContestPart create(Long contestId, Part part, Integer recruitCount) {
    ContestPart contestPart = new ContestPart();
    contestPart.contestId = contestId;
    contestPart.part = part;
    contestPart.recruitCount = recruitCount;
    return contestPart;
  }
}
