package com.microthon.contest.error;

import com.microthon.global.error.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/** 대회 오류 코드 */
@Getter
@RequiredArgsConstructor
public enum ContestErrorCode implements ErrorCode {
  CONTEST_NOT_FOUND("CONTEST-001", HttpStatus.NOT_FOUND, "찾을 수 없는 대회예요");

  private final String code;
  private final HttpStatus status;
  private final String message;
}
