package com.microthon.user.service;

import com.microthon.global.error.BusinessException;
import com.microthon.user.entity.TermsAgreement;
import com.microthon.user.entity.TermsType;
import com.microthon.user.entity.User;
import com.microthon.user.error.UserErrorCode;
import com.microthon.user.provided.UserFacade;
import com.microthon.user.repository.TermsAgreementRepository;
import com.microthon.user.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.Arrays;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class UserFacadeImpl implements UserFacade {

  private final UserRepository userRepository;
  private final TermsAgreementRepository termsAgreementRepository;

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

  /** 같은 이메일로 동시에 가입하면 하나만 성공 */
  private User saveUser(User user) {
    try {
      return userRepository.saveAndFlush(user);
    } catch (DataIntegrityViolationException exception) {
      throw new BusinessException(UserErrorCode.EMAIL_DUPLICATED);
    }
  }
}
