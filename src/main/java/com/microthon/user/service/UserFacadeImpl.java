package com.microthon.user.service;

import com.microthon.global.error.BusinessException;
import com.microthon.global.error.CommonErrorCode;
import com.microthon.user.entity.TermsAgreement;
import com.microthon.user.entity.TermsType;
import com.microthon.user.entity.User;
import com.microthon.user.entity.UserStatus;
import com.microthon.user.error.UserErrorCode;
import com.microthon.user.provided.UserFacade;
import com.microthon.user.repository.TermsAgreementRepository;
import com.microthon.user.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.Arrays;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class UserFacadeImpl implements UserFacade {

  private final UserRepository userRepository;
  private final TermsAgreementRepository termsAgreementRepository;
  private final PasswordEncoder passwordEncoder;

  @Override
  public Long createUser(
      String email, String passwordHash, boolean marketingAgreed, LocalDateTime now) {
    Long userId = saveUser(User.create(email, passwordHash)).getId();
    Arrays.stream(TermsType.values())
        .map(type ->
            TermsAgreement.create(
                userId, type, type != TermsType.MARKETING || marketingAgreed, now))
        .forEach(termsAgreementRepository::save);
    return userId;
  }

  /** 실패 횟수는 오류가 나도 저장해야 하므로 되돌리지 않음 */
  @Override
  @Transactional(noRollbackFor = BusinessException.class)
  public Long checkLogin(String email, String password, LocalDateTime now) {
    User user =
        userRepository
            .findByEmailForUpdate(email)
            .filter(found -> found.getStatus() == UserStatus.ACTIVE)
            .orElseThrow(() -> new BusinessException(UserErrorCode.LOGIN_FAILED));
    if (user.isLoginLocked(now)) {
      throw new BusinessException(UserErrorCode.LOGIN_LOCKED);
    }
    if (!passwordEncoder.matches(password, user.getPasswordHash())) {
      user.addLoginFailure(now);
      if (user.isLoginLocked(now)) {
        throw new BusinessException(UserErrorCode.LOGIN_LOCKED);
      }
      throw new BusinessException(UserErrorCode.LOGIN_FAILED);
    }
    user.resetLoginFailure();
    return user.getId();
  }

  @Override
  public void resetPassword(Long userId, String passwordHash, LocalDateTime now) {
    User user =
        userRepository
            .findById(userId)
            .filter(found -> found.getStatus() == UserStatus.ACTIVE)
            .orElseThrow(() -> new BusinessException(CommonErrorCode.NOT_FOUND));
    user.changePassword(passwordHash, now);
    user.resetLoginFailure();
  }

  /** 같은 이메일로 동시에 가입하면 하나만 성공 */
  private User saveUser(User user) {
    try {
      return userRepository.saveAndFlush(user);
    } catch (DataIntegrityViolationException exception) {
      throw new BusinessException(UserErrorCode.EMAIL_DUPLICATED);
    }
  }
}
