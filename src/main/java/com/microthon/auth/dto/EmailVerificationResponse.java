package com.microthon.auth.dto;

import java.time.LocalDateTime;

/** 인증 코드 발송 결과 */
public record EmailVerificationResponse(LocalDateTime resendAvailableAt) {}
