package com.microthon.global.security;

/** 로그인한 사용자. {@code @AuthenticationPrincipal}로 받음 */
public record LoginUser(Long userId) {}
