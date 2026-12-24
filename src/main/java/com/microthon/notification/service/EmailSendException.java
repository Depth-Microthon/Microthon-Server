package com.microthon.notification.service;

// 이메일 발송 중 발생한 예외를 표현
public class EmailSendException extends RuntimeException {
    public EmailSendException(String message, Throwable cause) {
      super(message, cause);
    }
}
