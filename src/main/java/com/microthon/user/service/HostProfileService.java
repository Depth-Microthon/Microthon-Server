package com.microthon.user.service;

import com.microthon.global.error.BusinessException;
import com.microthon.global.error.CommonErrorCode;
import com.microthon.user.dto.HostProfileRequest;
import com.microthon.user.dto.HostProfileResponse;
import com.microthon.user.entity.HostProfile;
import com.microthon.user.entity.HostType;
import com.microthon.user.entity.User;
import com.microthon.user.error.UserErrorCode;
import com.microthon.user.repository.HostProfileRepository;
import com.microthon.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 주최자 프로필 조회와 저장 */
@Service
@RequiredArgsConstructor
public class HostProfileService {

  private final UserRepository userRepository;
  private final HostProfileRepository hostProfileRepository;

  @Transactional(readOnly = true)
  public HostProfileResponse getHostProfile(Long userId) {
    return hostProfileRepository
        .findById(userId)
        .map(HostProfileResponse::from)
        .orElseThrow(() -> new BusinessException(UserErrorCode.HOST_PROFILE_NOT_FOUND));
  }

  @Transactional
  public HostProfileResponse saveHostProfile(Long userId, HostProfileRequest request) {
    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new BusinessException(CommonErrorCode.NOT_FOUND));
    if (!user.isProfileCompleted()) {
      throw new BusinessException(UserErrorCode.PROFILE_NOT_COMPLETED);
    }
    if (request.hostType() == HostType.ORGANIZATION
        && (request.orgName() == null || request.orgName().isBlank())) {
      throw new BusinessException(UserErrorCode.ORG_NAME_REQUIRED);
    }

    HostProfile hostProfile =
        hostProfileRepository.findById(userId).orElseGet(() -> HostProfile.create(userId));
    hostProfile.update(request.hostType(), request.orgName(), request.intro(), request.link());
    return HostProfileResponse.from(hostProfileRepository.save(hostProfile));
  }
}
