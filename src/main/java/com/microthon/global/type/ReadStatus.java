package com.microthon.global.type;

/** 링크 읽기 결과 */
public enum ReadStatus {
  READ,
  PRIVATE,
  ERROR,
  /** AI가 읽지 않는 링크 */
  NOT_TARGET
}
