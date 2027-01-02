package com.microthon.contest.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 평가 기준. 대회마다 3~7개이고 배점 합계는 100 */
@Entity
@Table(
    name = "evaluation_criterion",
    indexes = @Index(name = "idx_evaluation_criterion_contest_id", columnList = "contest_id"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EvaluationCriterion {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private Long contestId;

  @Column(nullable = false, length = 20)
  private String name;

  @Column(nullable = false, length = 200)
  private String description;

  /** 배점. 1~100 */
  @Column(nullable = false)
  private int maxScore;

  /** 주최자가 정한 순서 */
  @Column(nullable = false)
  private int sortOrder;

  public static EvaluationCriterion create(
      Long contestId, String name, String description, int maxScore, int sortOrder) {
    EvaluationCriterion criterion = new EvaluationCriterion();
    criterion.contestId = contestId;
    criterion.name = name;
    criterion.description = description;
    criterion.maxScore = maxScore;
    criterion.sortOrder = sortOrder;
    return criterion;
  }
}
