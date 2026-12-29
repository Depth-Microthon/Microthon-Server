package com.microthon.feedback.result;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * AI가 만든 최종 리포트. 점수는 넣지 않음
 *
 * @param criteria 평가 기준별 의견
 * @param serviceSummary 서비스 총평
 * @param parts 파트별 평가
 * @param changes 중간 피드백 대비 변화
 * @param nextChallenges 다음 도전
 */
public record FinalReportResult(
    List<Criterion> criteria,
    @JsonProperty("service_summary") ServiceSummary serviceSummary,
    List<PartFeedbackResult> parts,
    List<Change> changes,
    @JsonProperty("next_challenges") List<NextChallenge> nextChallenges) {

  public record Criterion(String name, String evidence) {}

  public record ServiceSummary(List<String> strengths, List<String> improvements) {}

  /**
   * @param point 중간 피드백에서 짚은 점
   * @param result 최종 제출에서 어떻게 바뀌었는지
   */
  public record Change(String point, String result, String evidence) {}

  /**
   * @param contestId 추천할 대회가 없으면 null
   */
  public record NextChallenge(String text, @JsonProperty("contest_id") Long contestId) {}
}
