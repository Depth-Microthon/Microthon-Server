package com.microthon.common.provided;

import java.util.List;

/** 대회의 처리 상황 조회 */
public interface ProcessStepReader {

  /** 처리 종류, 회차, 단계 번호 순서 */
  List<ProcessStepSummary> getSteps(Long contestId);
}
