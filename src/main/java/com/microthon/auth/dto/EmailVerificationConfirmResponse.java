package com.microthon.auth.dto;

import java.time.LocalDateTime;

/** 인증 코드 확인 결과. 이 시각까지 가입할 수 있음 */
public record EmailVerificationConfirmResponse(LocalDateTime verifiedExpiresAt) {}
