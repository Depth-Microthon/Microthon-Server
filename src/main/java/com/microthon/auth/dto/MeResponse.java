package com.microthon.auth.dto;

/** 현재 로그인한 사용자. 프로필 설정 전이면 nickname은 null */
public record MeResponse(Long userId, String email, String nickname, boolean profileCompleted) {}
