package com.microthon.user.dto;

import com.microthon.user.entity.HostProfile;
import com.microthon.user.entity.HostType;

public record HostProfileResponse(HostType hostType, String orgName, String intro, String link) {

  public static HostProfileResponse from(HostProfile hostProfile) {
    return new HostProfileResponse(
        hostProfile.getHostType(),
        hostProfile.getOrgName(),
        hostProfile.getIntro(),
        hostProfile.getLink());
  }
}
