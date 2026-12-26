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
  PROFILE_ALREADY_COMPLETED("USER-005", HttpStatus.CONFLICT, "프로필을 이미 설정했어요"),
  NICKNAME_CHANGE_TOO_EARLY("USER-006", HttpStatus.CONFLICT, "닉네임은 30일에 한 번만 바꿀 수 있어요"),
  PROFILE_NOT_COMPLETED("USER-007", HttpStatus.CONFLICT, "프로필을 먼저 설정해 주세요"),
  PASSWORD_MISMATCH("USER-008", HttpStatus.BAD_REQUEST, "현재 비밀번호가 맞지 않아요"),
  ORG_NAME_REQUIRED("USER-009", HttpStatus.BAD_REQUEST, "단체 이름을 입력해주세요"),
  HOST_PROFILE_NOT_FOUND("USER-010", HttpStatus.NOT_FOUND, "주최자 프로필이 아직 없어요");

  private final String code;
  private final HttpStatus status;
  private final String message;
}
