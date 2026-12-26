package com.microthon.user.entity;

import com.microthon.global.entity.BaseTimeEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 주최자 프로필. 사용자 한 명당 하나만 있다. */
@Entity
@Table(name = "host_profile")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class HostProfile extends BaseTimeEntity {

  @Id private Long userId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 30)
  private HostType hostType;

  /** 단체일 때만 있다. */
  @Column(length = 30)
  private String orgName;

  @Column(length = 100)
  private String intro;

  @Column(length = 500)
  private String link;

  public static HostProfile create(Long userId) {
    HostProfile hostProfile = new HostProfile();
    hostProfile.userId = userId;
    return hostProfile;
  }

  public void update(HostType hostType, String orgName, String intro, String link) {
    this.hostType = hostType;
    this.orgName = hostType == HostType.ORGANIZATION ? orgName : null;
    this.intro = intro;
    this.link = link == null || link.isBlank() ? null : link;
  }
}
