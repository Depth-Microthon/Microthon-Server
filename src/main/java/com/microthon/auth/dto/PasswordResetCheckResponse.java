package com.microthon.auth.dto;

import java.time.LocalDateTime;

/** 재설정 링크 확인 결과. 쓸 수 없는 링크면 expiresAt은 null */
public record PasswordResetCheckResponse(boolean valid, LocalDateTime expiresAt) {}
