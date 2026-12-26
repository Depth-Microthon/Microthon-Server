package com.microthon.user.provided;

/**
 * 다른 패키지에 공개하는 사용자 정보
 *
 * @param nickname 프로필 설정 전이면 null
 * @param bio 입력하지 않았으면 null
 * @param active 탈퇴한 사용자면 false
 */
public record UserSummary(
    Long userId,
    String email,
    String nickname,
    String bio,
    boolean profileCompleted,
    boolean active) {}
