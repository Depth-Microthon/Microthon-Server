package com.microthon.feedback.result;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.microthon.global.type.Part;
import java.util.List;

/**
 * AI가 만든 파트 하나의 피드백
 *
 * @param strengths 잘한 점 1~2개
 * @param improvements 개선할 점 2~3개
 * @param nextAction 다음에 할 일
 */
public record PartFeedbackResult(
    Part part,
    List<String> strengths,
    List<Improvement> improvements,
    @JsonProperty("next_action") String nextAction) {

  /**
   * @param point 개선할 점
   * @param how 개선 방법
   */
  public record Improvement(String point, String how) {}
}
