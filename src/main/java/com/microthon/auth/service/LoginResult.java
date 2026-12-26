package com.microthon.auth.service;

/** 로그인한 사용자와 쿠키에 넣을 토큰 */
public record LoginResult(Long userId, String token) {}
