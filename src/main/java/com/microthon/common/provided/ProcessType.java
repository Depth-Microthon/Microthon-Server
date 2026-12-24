package com.microthon.common.provided;

/** 예약 처리 종류 */
public enum ProcessType {
  /** 모집 시작 */
  RECRUIT_START,
  /** 모집 마감, 대회 시작 */
  CONTEST_START,
  /** 매칭 복구 기한 */
  MATCHING_TIMEOUT,
  /** 회차 마감 전 알림 */
  DEADLINE_REMINDER,
  /** 중간 점검 마감 */
  MID_DEADLINE,
  /** 제출 마감 */
  SUBMIT_DEADLINE,
  /** 수상 확정 요청 알림 */
  AWARD_REMINDER,
  /** 결과 발표 */
  RESULT_ANNOUNCE
}
