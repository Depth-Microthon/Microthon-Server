package com.microthon.auth.dto;

import com.microthon.global.web.KeepWhitespace;
import com.microthon.user.provided.PasswordRule;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** 가입 요청 */
public record SignupRequest(
    @NotBlank(message = "이메일을 입력해주세요")
        @Email(message = "올바른 이메일을 입력해주세요")
        @Size(max = 64, message = "이메일은 64자까지 입력할 수 있어요")
        String email,
    @KeepWhitespace
        @NotNull(message = "비밀번호를 입력해주세요")
        @Pattern(regexp = PasswordRule.REGEXP, message = PasswordRule.MESSAGE)
        String password,
    @NotNull(message = "약관 동의가 필요해요") @Valid Agreements agreements) {

  /** 약관 동의. marketing만 선택 */
  public record Agreements(
      @AssertTrue(message = "이용약관에 동의해주세요") boolean terms,
      @AssertTrue(message = "개인정보 처리에 동의해주세요") boolean privacy,
      @AssertTrue(message = "만 14세 이상만 가입할 수 있어요") boolean age14,
      boolean marketing) {}
}
