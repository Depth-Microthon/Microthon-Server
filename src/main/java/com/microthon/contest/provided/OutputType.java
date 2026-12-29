package com.microthon.contest.provided;

/** 결과물 형태. NONE이 아니면 최종 제출에 서비스 링크가 필요 */
public enum OutputType {
  /** 웹 */
  WEB,
  /** 앱 */
  APP,
  /** 웹·앱 무관 */
  WEB_OR_APP,
  /** 서비스 없음 */
  NONE
}
