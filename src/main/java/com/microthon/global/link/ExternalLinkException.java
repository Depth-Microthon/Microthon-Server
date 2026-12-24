package com.microthon.global.link;

import lombok.Getter;

/** 외부 링크 접속 실패 */
@Getter
class ExternalLinkException extends RuntimeException {

  private final Reason reason;

  ExternalLinkException(Reason reason, String message) {
    super(message);
    this.reason = reason;
  }

  ExternalLinkException(Reason reason, Throwable cause) {
    super(cause);
    this.reason = reason;
  }

  enum Reason {
    /** 접속하면 안 되는 주소 */
    BLOCKED,
    /** 제한 시간 초과 */
    TIMEOUT,
    /** 연결 실패, 너무 많은 리다이렉트 */
    FAILED
  }
}
