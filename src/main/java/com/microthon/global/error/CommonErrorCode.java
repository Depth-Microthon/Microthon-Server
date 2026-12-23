package com.microthon.global.error;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/** 공통 오류 코드 */
@Getter
@RequiredArgsConstructor
public enum CommonErrorCode implements ErrorCode {
  INVALID_INPUT("COMMON-400", HttpStatus.BAD_REQUEST, "입력한 내용을 확인해주세요"),
  UNAUTHENTICATED("COMMON-401", HttpStatus.UNAUTHORIZED, "로그인이 필요해요"),
  FORBIDDEN("COMMON-403", HttpStatus.FORBIDDEN, "이 작업을 할 수 있는 권한이 없어요"),
  NOT_FOUND("COMMON-404", HttpStatus.NOT_FOUND, "찾을 수 없어요"),
  VERSION_CONFLICT("COMMON-409", HttpStatus.CONFLICT, "다른 팀원이 먼저 수정했어요. 최신 내용을 불러온 뒤 다시 저장해주세요"),
  TOO_MANY_REQUESTS("COMMON-429", HttpStatus.TOO_MANY_REQUESTS, "요청이 너무 많아요. 잠시 후 다시 시도해주세요"),
  INTERNAL_ERROR("COMMON-500", HttpStatus.INTERNAL_SERVER_ERROR, "일시적인 오류예요. 잠시 후 다시 시도해주세요");

  private final String code;
  private final HttpStatus status;
  private final String message;

  /** HTTP 상태를 공통 오류로 변환. 405는 404로, 표에 없는 4xx는 400으로 묶음 */
  static CommonErrorCode fromStatus(int status) {
    return switch (status) {
      case 401 -> UNAUTHENTICATED;
      case 403 -> FORBIDDEN;
      case 404, 405 -> NOT_FOUND;
      case 409 -> VERSION_CONFLICT;
      case 429 -> TOO_MANY_REQUESTS;
      default -> status >= 400 && status < 500 ? INVALID_INPUT : INTERNAL_ERROR;
    };
  }
}
