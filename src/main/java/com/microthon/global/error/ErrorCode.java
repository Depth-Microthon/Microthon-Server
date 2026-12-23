package com.microthon.global.error;

import org.springframework.http.HttpStatus;

/** 패키지별 오류 코드가 구현하는 인터페이스 */
public interface ErrorCode {

  /** 예: {@code CONTEST-001} */
  String getCode();

  HttpStatus getStatus();

  /** 화면에 보여 줄 문장 */
  String getMessage();
}
