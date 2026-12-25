package com.microthon.user.error;

import com.microthon.global.error.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/** 사용자 오류 코드 */
@Getter
@RequiredArgsConstructor
public enum UserErrorCode implements ErrorCode {
  EMAIL_DUPLICATED("USER-001", HttpStatus.CONFLICT, "이미 가입한 이메일이에요");

  private final String code;
  private final HttpStatus status;
  private final String message;
}
