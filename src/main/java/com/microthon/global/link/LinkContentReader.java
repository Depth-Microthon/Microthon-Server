package com.microthon.global.link;

/** 제출 링크 확인과 내용 읽기. 트랜잭션 안에서 호출 금지 */
public interface LinkContentReader {

  /** 서비스 링크가 열리는지 확인 */
  boolean checkReachable(String url);

  /** AI가 읽을 수 있는지 확인. 확인하지 못하면 null */
  Boolean checkReadable(String url);

  /** 내용 읽기. 실패해도 예외 대신 readStatus로 알림 */
  LinkContent read(String url);
}
