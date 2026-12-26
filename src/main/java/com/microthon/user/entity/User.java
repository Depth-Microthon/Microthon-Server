package com.microthon.user.entity;

import com.microthon.global.entity.BaseCreatedTimeEntity;
import com.microthon.global.type.Part;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Duration;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 사용자 계정, 프로필. 프로필 설정 전에는 프로필 항목이 비어 있습니다. */
@Entity
@Table(
    name = "users",
    uniqueConstraints = {
      @UniqueConstraint(name = "uk_users_email", columnNames = "email"),
      @UniqueConstraint(name = "uk_users_nickname", columnNames = "nickname")
    })
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User extends BaseCreatedTimeEntity {

  private static final Duration NICKNAME_CHANGE_INTERVAL = Duration.ofDays(30);
  private static final int MAX_LOGIN_FAIL_COUNT = 5;
  private static final Duration LOGIN_LOCK_DURATION = Duration.ofMinutes(10);

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** 앞뒤 공백을 지우고 소문자로 바꾼 값으로 설정. */
  @Column(nullable = false, length = 64)
  private String email;

  @Column(nullable = false, length = 100)
  private String passwordHash;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 30)
  private UserStatus status;

  @Column(length = 12)
  private String nickname;

  private LocalDateTime nicknameChangedAt;

  /** 1 처음이에요, 2 조금 해봤어요, 3 익숙해요. 본인만 조회 */
  private Integer experienceLevel;

  @Enumerated(EnumType.STRING)
  @Column(length = 30)
  private Part interestPart;

  @Column(length = 50)
  private String bio;

  @Column(nullable = false)
  private boolean profileCompleted;

  @Column(nullable = false)
  private int loginFailCount;

  private LocalDateTime loginLockedUntil;

  private LocalDateTime passwordChangedAt;

  private LocalDateTime profileUpdatedAt;

  private LocalDateTime withdrawnAt;

  /** 가입 직후의 계정. 프로필은 나중에 설정 */
  public static User create(String email, String passwordHash) {
    User user = new User();
    user.email = email;
    user.passwordHash = passwordHash;
    user.status = UserStatus.ACTIVE;
    return user;
  }

  public boolean isLoginLocked(LocalDateTime now) {
    return loginLockedUntil != null && now.isBefore(loginLockedUntil);
  }

  /** 5번 틀리면 잠그고 처음부터 다시 셈 */
  public void addLoginFailure(LocalDateTime now) {
    loginFailCount++;
    if (loginFailCount >= MAX_LOGIN_FAIL_COUNT) {
      loginFailCount = 0;
      loginLockedUntil = now.plus(LOGIN_LOCK_DURATION);
    }
  }

  public void resetLoginFailure() {
    loginFailCount = 0;
    loginLockedUntil = null;
  }

  public void changePassword(String newPasswordHash, LocalDateTime now) {
    passwordHash = newPasswordHash;
    passwordChangedAt = now;
  }

  /** 첫 프로필 설정. 닉네임 변경으로 세지 않음 */
  public void completeProfile(
      String nickname, Integer experienceLevel, Part interestPart, String bio, LocalDateTime now) {
    this.nickname = nickname;
    this.experienceLevel = experienceLevel;
    this.interestPart = interestPart;
    this.bio = bio == null || bio.isBlank() ? null : bio;
    profileCompleted = true;
    profileUpdatedAt = now;
  }

  /** 닉네임을 다시 바꿀 수 있는 시각. 바꾼 적이 없으면 null임. */
  public LocalDateTime getNicknameChangeableAt() {
    return nicknameChangedAt == null ? null : nicknameChangedAt.plus(NICKNAME_CHANGE_INTERVAL);
  }

  public boolean canChangeNickname(LocalDateTime now) {
    LocalDateTime changeableAt = getNicknameChangeableAt();
    return changeableAt == null || !now.isBefore(changeableAt);
  }

  public void changeNickname(String nickname, LocalDateTime now) {
    this.nickname = nickname;
    this.nicknameChangedAt = now;
    this.profileUpdatedAt = now;
  }

  /** null인 값은 바꾸지 않음. 한 줄 소개는 빈 문자열을 보내면 지움. */
  public void updateProfile(
      Integer experienceLevel, Part interestPart, String bio, LocalDateTime now) {
    if (experienceLevel != null) {
      this.experienceLevel = experienceLevel;
    }
    if (interestPart != null) {
      this.interestPart = interestPart;
    }
    if (bio != null) {
      this.bio = bio.isBlank() ? null : bio;
    }
    this.profileUpdatedAt = now;
  }
}
