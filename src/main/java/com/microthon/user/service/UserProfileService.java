package com.microthon.user.service;

import com.microthon.global.error.BusinessException;
import com.microthon.global.error.CommonErrorCode;
import com.microthon.user.dto.MarketingConsentRequest;
import com.microthon.user.dto.MarketingConsentResponse;
import com.microthon.user.dto.MyInfoResponse;
import com.microthon.user.dto.NicknameAvailabilityResponse;
import com.microthon.user.dto.NicknameRule;
import com.microthon.user.dto.ProfileCreateRequest;
import com.microthon.user.dto.ProfileResponse;
import com.microthon.user.dto.ProfileUpdateRequest;
import com.microthon.user.entity.TermsAgreement;
import com.microthon.user.entity.TermsType;
import com.microthon.user.entity.User;
import com.microthon.user.error.UserErrorCode;
import com.microthon.user.repository.TermsAgreementRepository;
import com.microthon.user.repository.UserRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 프로필 설정 */
@Service
@Transactional
@RequiredArgsConstructor
public class UserProfileService {
  private final TermsAgreementRepository termsAgreementRepository;
  private final UserRepository userRepository;
  private final Clock clock;

  @Transactional(readOnly = true)
  public NicknameAvailabilityResponse checkNickname(Long userId, String rawNickname) {
    String nickname = rawNickname.strip();
    if (!nickname.matches(NicknameRule.REGEXP)) {
      return new NicknameAvailabilityResponse(false, NicknameRule.MESSAGE);
    }
    if (userRepository.existsByNicknameIgnoreCaseAndIdNot(nickname, userId)) {
      return new NicknameAvailabilityResponse(
          false, UserErrorCode.NICKNAME_DUPLICATED.getMessage());
    }
    return new NicknameAvailabilityResponse(true, null);
  }

  @Transactional
  public ProfileResponse updateProfile(Long userId, ProfileUpdateRequest request) {
    User user = getUser(userId);
    if (!user.isProfileCompleted()) {
      throw new BusinessException(UserErrorCode.PROFILE_NOT_COMPLETED);
    }

    LocalDateTime now = LocalDateTime.now(clock);
    String nickname = request.nickname();
    if (nickname != null && !nickname.equals(user.getNickname())) {
      if (!user.canChangeNickname(now)) {
        throw new BusinessException(UserErrorCode.NICKNAME_CHANGE_TOO_EARLY);
      }
      if (userRepository.existsByNicknameIgnoreCaseAndIdNot(nickname, userId)) {
        throw new BusinessException(UserErrorCode.NICKNAME_DUPLICATED);
      }
      user.changeNickname(nickname, now);
    }

    user.updateProfile(request.experienceLevel(), request.interestPart(), request.bio(), now);
    save(user);
    return ProfileResponse.from(user);
  }

  public ProfileResponse createProfile(Long userId, ProfileCreateRequest request) {
    User user = getUser(userId);
    if (user.isProfileCompleted()) {
      throw new BusinessException(UserErrorCode.PROFILE_ALREADY_COMPLETED);
    }
    checkDuplicated(userId, request.nickname());
    user.completeProfile(
        request.nickname(),
        request.experienceLevel(),
        request.interestPart(),
        request.bio(),
        LocalDateTime.now(clock));
    return save(user);
  }

  @Transactional(readOnly = true)
  public MyInfoResponse getMyInfo(Long userId) {
    User user = getUser(userId);
    boolean marketingAgreed =
        termsAgreementRepository
            .findByUserIdAndTermsType(userId, TermsType.MARKETING)
            .map(TermsAgreement::isAgreed)
            .orElse(false);
    return MyInfoResponse.of(user, marketingAgreed);
  }

  @Transactional
  public MarketingConsentResponse changeMarketingConsent(
      Long userId, MarketingConsentRequest request) {
    LocalDateTime now = LocalDateTime.now(clock);
    boolean agreed = request.agreed();
    TermsAgreement agreement =
        termsAgreementRepository
            .findByUserIdAndTermsType(userId, TermsType.MARKETING)
            .orElseGet(() ->
                termsAgreementRepository.save(
                    TermsAgreement.create(userId, TermsType.MARKETING, agreed, now)));
    if (agreement.isAgreed() != agreed) {
      agreement.changeAgreement(agreed, now);
    }
    return new MarketingConsentResponse(agreement.isAgreed(), agreement.getAgreedAt());
  }

  private User getUser(Long userId) {
    return userRepository
        .findById(userId)
        .orElseThrow(() -> new BusinessException(CommonErrorCode.NOT_FOUND));
  }

  private void checkDuplicated(Long userId, String nickname) {
    if (userRepository.existsByNicknameIgnoreCaseAndIdNot(nickname, userId)) {
      throw new BusinessException(UserErrorCode.NICKNAME_DUPLICATED);
    }
  }

  /** 같은 닉네임을 동시에 저장하면 하나만 성공 */
  private ProfileResponse save(User user) {
    try {
      return ProfileResponse.from(userRepository.saveAndFlush(user));
    } catch (DataIntegrityViolationException exception) {
      throw new BusinessException(UserErrorCode.NICKNAME_DUPLICATED);
    }
  }
}
