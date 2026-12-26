package com.microthon.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** 인증 코드 확인 요청 */
public record EmailVerificationConfirmRequest(
    @NotBlank(message = "이메일을 입력해주세요")
        @Email(message = "올바른 이메일을 입력해주세요")
        @Size(max = 64, message = "이메일은 64자까지 입력할 수 있어요")
        String email,
    @NotNull(message = "인증 코드를 입력해주세요") @Pattern(regexp = "[0-9]{6}", message = "인증 코드는 숫자 6자리예요")
        String code) {}
