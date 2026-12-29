package com.microthon.contest.entity;

/** 대회 취소 유형 */
public enum ContestCancelType {
  /** 주최자 취소 */
  HOST,
  /** 대회 시작 때 팀이 0개 */
  NO_TEAM,
  /** 팀 매칭 복구 기한 초과 */
  MATCHING_FAILED
}
