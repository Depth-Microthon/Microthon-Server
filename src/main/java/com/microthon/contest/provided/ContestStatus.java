package com.microthon.contest.provided;

/** 대회 상태. 앞으로만 바뀜 */
public enum ContestStatus {
  /** 준비 중. 주최자만 볼 수 있음 */
  DRAFT,
  /** 모집 예정 */
  SCHEDULED,
  /** 모집 중. 모집 마감 뒤 팀 매칭이 끝날 때까지도 이 상태 */
  RECRUITING,
  /** 진행 중 */
  IN_PROGRESS,
  /** 심사 중 */
  JUDGING,
  /** 종료 */
  ENDED,
  /** 취소됨 */
  CANCELED
}
