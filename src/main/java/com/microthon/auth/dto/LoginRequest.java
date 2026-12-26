package com.microthon.auth.dto;

import com.microthon.global.web.KeepWhitespace;
import jakarta.validation.constraints.NotBlank;

/** 로그인 요청 */
public record LoginRequest(
    @NotBlank(message = "이메일을 입력해주세요") String email,
    @KeepWhitespace @NotBlank(message = "비밀번호를 입력해주세요") String password,
    boolean keepLoggedIn) {}
