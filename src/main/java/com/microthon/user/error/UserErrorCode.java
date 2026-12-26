package com.microthon.user.error;

import com.microthon.global.error.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/** 사용자 오류 코드 */
@Getter
@RequiredArgsConstructor
public enum UserErrorCode implements ErrorCode {
  EMAIL_DUPLICATED("USER-001", HttpStatus.CONFLICT, "이미 가입한 이메일이에요"),
  LOGIN_FAILED("USER-002", HttpStatus.UNAUTHORIZED, "이메일 또는 비밀번호가 맞지 않아요"),
  LOGIN_LOCKED("USER-003", HttpStatus.TOO_MANY_REQUESTS, "로그인에 5번 실패해 10분 동안 잠겼어요"),
  NICKNAME_DUPLICATED("USER-004", HttpStatus.CONFLICT, "이미 사용 중인 닉네임이에요"),
  PROFILE_ALREADY_COMPLETED("USER-005", HttpStatus.CONFLICT, "프로필을 이미 설정했어요");

  private final String code;
  private final HttpStatus status;
  private final String message;
}
