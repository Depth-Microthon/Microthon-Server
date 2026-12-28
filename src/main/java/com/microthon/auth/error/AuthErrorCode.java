package com.microthon.auth.error;

import com.microthon.global.error.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/** 인증 오류 코드 */
@Getter
@RequiredArgsConstructor
public enum AuthErrorCode implements ErrorCode {
  REJOIN_RESTRICTED("AUTH-002", HttpStatus.CONFLICT, "탈퇴한 뒤 30일 동안은 같은 이메일로 가입할 수 없어요"),
  RESEND_TOO_SOON("AUTH-003", HttpStatus.TOO_MANY_REQUESTS, "메일은 60초에 한 번만 보낼 수 있어요"),
  DAILY_LIMIT_REACHED("AUTH-004", HttpStatus.TOO_MANY_REQUESTS, "오늘 보낼 수 있는 메일을 모두 보냈어요"),
  CODE_MISMATCH("AUTH-005", HttpStatus.BAD_REQUEST, "인증 코드가 맞지 않아요"),
  CODE_UNAVAILABLE("AUTH-006", HttpStatus.BAD_REQUEST, "쓸 수 없는 인증 코드예요. 새 코드를 받아주세요"),
  EMAIL_NOT_VERIFIED("AUTH-007", HttpStatus.BAD_REQUEST, "이메일 인증을 먼저 완료해주세요"),
  RESET_LINK_UNAVAILABLE("AUTH-008", HttpStatus.BAD_REQUEST, "쓸 수 없는 링크예요. 재설정 메일을 다시 받아주세요"),
  EMAIL_NOT_SEND("AUTH-009", HttpStatus.INTERNAL_SERVER_ERROR, "이메일 발송에 실패했습니다.");

  private final String code;
  private final HttpStatus status;
  private final String message;
}
