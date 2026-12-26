package com.microthon.user.dto;

import com.microthon.global.web.KeepWhitespace;
import com.microthon.user.provided.PasswordRule;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record PasswordChangeRequest(
    @KeepWhitespace @NotBlank(message = "현재 비밀번호를 입력해주세요") String currentPassword,
    @KeepWhitespace
        @NotNull(message = "새 비밀번호를 입력해주세요")
        @Pattern(regexp = PasswordRule.REGEXP, message = PasswordRule.MESSAGE)
        String newPassword) {}
