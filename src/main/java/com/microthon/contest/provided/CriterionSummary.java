package com.microthon.contest.provided;

/** 다른 패키지에 공개하는 평가 기준 */
public record CriterionSummary(
    Long criterionId, String name, String description, int maxScore, int sortOrder) {}
