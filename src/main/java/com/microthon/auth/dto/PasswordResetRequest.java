package com.microthon.auth.dto;

import com.microthon.global.web.KeepWhitespace;
import com.microthon.user.provided.PasswordRule;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/** 새 비밀번호 저장 요청 */
public record PasswordResetRequest(
    @KeepWhitespace
        @NotNull(message = "비밀번호를 입력해주세요")
        @Pattern(regexp = PasswordRule.REGEXP, message = PasswordRule.MESSAGE)
        String newPassword) {}
