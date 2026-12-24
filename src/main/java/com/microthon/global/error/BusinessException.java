package com.microthon.global.error;

import java.util.List;
import lombok.Getter;

/** 업무 규칙을 어겼을 때 던지는 예외 */
@Getter
public class BusinessException extends RuntimeException {

  private final transient ErrorCode errorCode;
  private final transient List<FieldMessage> fieldErrors;

  public BusinessException(ErrorCode errorCode) {
    this(errorCode, errorCode.getMessage(), List.of());
  }

  /** 화면 문구를 직접 정할 때 사용 */
  public BusinessException(ErrorCode errorCode, String message) {
    this(errorCode, message, List.of());
  }

  /** 항목별 이유를 함께 보낼 때 사용 */
  public BusinessException(ErrorCode errorCode, List<FieldMessage> fieldErrors) {
    this(errorCode, errorCode.getMessage(), fieldErrors);
  }

  private BusinessException(ErrorCode errorCode, String message, List<FieldMessage> fieldErrors) {
    super(message);
    this.errorCode = errorCode;
    this.fieldErrors = List.copyOf(fieldErrors);
  }
}
