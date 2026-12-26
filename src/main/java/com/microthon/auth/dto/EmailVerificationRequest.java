package com.microthon.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 인증 코드 발송 요청 */
public record EmailVerificationRequest(
    @NotBlank(message = "이메일을 입력해주세요")
        @Email(message = "올바른 이메일을 입력해주세요")
        @Size(max = 64, message = "이메일은 64자까지 입력할 수 있어요")
        String email) {}
