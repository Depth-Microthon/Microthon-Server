package com.microthon.feedback.entity;

import com.microthon.global.entity.BaseCreatedTimeEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 만족도 별점. 한 대회에 한 번만 남기고 수정할 수 없음 */
@Entity
@Table(
    name = "rating",
    uniqueConstraints =
        @UniqueConstraint(
            name = "uk_rating_contest_id_user_id",
            columnNames = {"contest_id", "user_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Rating extends BaseCreatedTimeEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private Long contestId;

  @Column(nullable = false)
  private Long userId;

  /** 1~5 */
  @Column(nullable = false)
  private int score;

  public static Rating create(Long contestId, Long userId, int score) {
    Rating rating = new Rating();
    rating.contestId = contestId;
    rating.userId = userId;
    rating.score = score;
    return rating;
  }
}
