package com.microthon.feedback.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 대회별 AI 사용량. 대회마다 하나 */
@Entity
@Table(name = "ai_usage")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AiUsage {

  @Id private Long contestId;

  @Column(nullable = false)
  private int generateCount;

  @Column(nullable = false)
  private int failCount;

  @Column(nullable = false)
  private long inputTokens;

  @Column(nullable = false)
  private long outputTokens;

  @Column(nullable = false)
  private LocalDateTime updatedAt;

  public static AiUsage create(Long contestId, LocalDateTime now) {
    AiUsage usage = new AiUsage();
    usage.contestId = contestId;
    usage.updatedAt = now;
    return usage;
  }

  public void addGenerated(long inputTokens, long outputTokens, LocalDateTime now) {
    generateCount++;
    addTokens(inputTokens, outputTokens, now);
  }

  /** 실패해도 사용한 토큰은 비용이 나가므로 함께 기록 */
  public void addFailed(long inputTokens, long outputTokens, LocalDateTime now) {
    failCount++;
    addTokens(inputTokens, outputTokens, now);
  }

  private void addTokens(long inputTokens, long outputTokens, LocalDateTime now) {
    this.inputTokens += inputTokens;
    this.outputTokens += outputTokens;
    this.updatedAt = now;
  }
}
