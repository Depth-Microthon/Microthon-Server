package com.microthon.user.dto;

/** 닉네임 규칙. 2~12자, 한글·영문·숫자 */
public final class NicknameRule {

  public static final String REGEXP = "[가-힣A-Za-z0-9]{2,12}";

  public static final String MESSAGE = "닉네임은 한글, 영문, 숫자로 2~12자까지 입력해주세요";

  private NicknameRule() {}
}
