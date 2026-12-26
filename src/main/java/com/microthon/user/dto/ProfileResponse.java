package com.microthon.user.dto;

import com.microthon.global.type.Part;
import com.microthon.user.entity.User;

/** 프로필 */
public record ProfileResponse(
    String nickname, Integer experienceLevel, Part interestPart, String bio) {

  public static ProfileResponse from(User user) {
    return new ProfileResponse(
        user.getNickname(), user.getExperienceLevel(), user.getInterestPart(), user.getBio());
  }
}
