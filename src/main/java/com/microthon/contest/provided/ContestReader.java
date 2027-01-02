package com.microthon.contest.provided;

import java.util.List;

/** 대회 조회 */
public interface ContestReader {

  /** 없는 대회면 예외. 준비 중이거나 취소된 대회도 조회되므로 부르는 쪽에서 상태를 확인 */
  ContestSummary getContest(Long contestId);

  /** 주최자가 정한 순서로 정렬. 평가 기준이 없으면 빈 목록 */
  List<CriterionSummary> getCriteria(Long contestId);

  /** 주최자가 아니면 예외. 대회가 있는지 드러나지 않도록 없는 대회와 같은 오류로 응답 */
  void assertHost(Long contestId, Long userId);
}
