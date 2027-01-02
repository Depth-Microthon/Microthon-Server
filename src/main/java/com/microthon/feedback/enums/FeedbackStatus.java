package com.microthon.feedback.enums;

/** 피드백 생성 상태 */
public enum FeedbackStatus {
  /** 생성을 기다리거나 생성 중. 재시도를 기다릴 때도 포함 */
  GENERATING,
  COMPLETED,
  /** 재시도까지 모두 실패 */
  FAILED,
  /** 읽은 자료가 부족해 만들지 않음 */
  NO_DATA
}
