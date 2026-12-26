package com.microthon.user.provided;

/** 비밀번호 규칙. 8~20자, 영문·숫자·특수문자 각 1자 이상 */
public final class PasswordRule {

  public static final String REGEXP = "(?=.*[A-Za-z])(?=.*[0-9])(?=.*[!-/:-@\\[-`{-~])[!-~]{8,20}";

  public static final String MESSAGE = "비밀번호는 영문, 숫자, 특수문자를 포함해 8~20자로 입력해주세요";

  private PasswordRule() {}
}
