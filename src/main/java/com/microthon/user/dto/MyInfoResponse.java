package com.microthon.user.dto;

import com.microthon.global.type.Part;
import com.microthon.user.entity.User;
import java.time.LocalDateTime;

public record MyInfoResponse(
    String email,
    String nickname,
    Integer experienceLevel,
    Part interestPart,
    String bio,
    boolean marketingAgreed,
    LocalDateTime nicknameChangeableAt) {

  public static MyInfoResponse of(User user, boolean marketingAgreed) {
    return new MyInfoResponse(
        user.getEmail(),
        user.getNickname(),
        user.getExperienceLevel(),
        user.getInterestPart(),
        user.getBio(),
        marketingAgreed,
        user.getNicknameChangeableAt());
  }
}
