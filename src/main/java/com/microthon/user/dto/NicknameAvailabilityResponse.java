package com.microthon.user.dto;

/** 닉네임 확인 결과. 쓸 수 있으면 reason은 null */
public record NicknameAvailabilityResponse(boolean available, String reason) {}
