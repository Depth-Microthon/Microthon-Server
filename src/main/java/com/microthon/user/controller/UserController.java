package com.microthon.user.controller;

import com.microthon.global.security.LoginUser;
import com.microthon.user.dto.HostProfileRequest;
import com.microthon.user.dto.HostProfileResponse;
import com.microthon.user.dto.MarketingConsentRequest;
import com.microthon.user.dto.MarketingConsentResponse;
import com.microthon.user.dto.MyInfoResponse;
import com.microthon.user.dto.NicknameAvailabilityResponse;
import com.microthon.user.dto.PasswordChangeRequest;
import com.microthon.user.dto.ProfileCreateRequest;
import com.microthon.user.dto.ProfileResponse;
import com.microthon.user.dto.ProfileUpdateRequest;
import com.microthon.user.service.HostProfileService;
import com.microthon.user.service.UserPasswordService;
import com.microthon.user.service.UserProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

  private final UserProfileService userProfileService;
  private final UserPasswordService userPasswordService;
  private final HostProfileService hostProfileService;

  @Operation(summary = "닉네임 사용 가능 확인")
  @GetMapping("/nickname-availability")
  public NicknameAvailabilityResponse checkNickname(
      @Parameter(hidden = true) @AuthenticationPrincipal LoginUser loginUser,
      @RequestParam String nickname) {
    return userProfileService.checkNickname(loginUser.userId(), nickname);
  }

  @Operation(summary = "첫 프로필 저장")
  @PostMapping("/me/profile")
  public ProfileResponse createProfile(
      @Parameter(hidden = true) @AuthenticationPrincipal LoginUser loginUser,
      @Valid @RequestBody ProfileCreateRequest request) {
    return userProfileService.createProfile(loginUser.userId(), request);
  }

  @Operation(summary = "내 프로필 수정")
  @PatchMapping("/me/profile")
  public ProfileResponse updateProfile(
      @Parameter(hidden = true) @AuthenticationPrincipal LoginUser loginUser,
      @Valid @RequestBody ProfileUpdateRequest request) {
    return userProfileService.updateProfile(loginUser.userId(), request);
  }

  @Operation(summary = "내 정보 조회")
  @GetMapping("/me")
  public MyInfoResponse getMyInfo(
      @Parameter(hidden = true) @AuthenticationPrincipal LoginUser loginUser) {
    return userProfileService.getMyInfo(loginUser.userId());
  }

  @Operation(summary = "마케팅 메일 동의 변경")
  @PatchMapping("/me/marketing-consent")
  public MarketingConsentResponse changeMarketingConsent(
      @Parameter(hidden = true) @AuthenticationPrincipal LoginUser loginUser,
      @Valid @RequestBody MarketingConsentRequest request) {
    return userProfileService.changeMarketingConsent(loginUser.userId(), request);
  }

  @Operation(summary = "비밀번호 변경")
  @PatchMapping("/me/password")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void changePassword(
      @Parameter(hidden = true) @AuthenticationPrincipal LoginUser loginUser,
      @Valid @RequestBody PasswordChangeRequest request) {
    userPasswordService.changePassword(loginUser.userId(), request);
  }

  @Operation(summary = "내 주최자 프로필 조회")
  @GetMapping("/me/host-profile")
  public HostProfileResponse getHostProfile(
      @Parameter(hidden = true) @AuthenticationPrincipal LoginUser loginUser) {
    return hostProfileService.getHostProfile(loginUser.userId());
  }

  @Operation(summary = "내 주최자 프로필 저장")
  @PutMapping("/me/host-profile")
  public HostProfileResponse saveHostProfile(
      @Parameter(hidden = true) @AuthenticationPrincipal LoginUser loginUser,
      @Valid @RequestBody HostProfileRequest request) {
    return hostProfileService.saveHostProfile(loginUser.userId(), request);
  }
}
