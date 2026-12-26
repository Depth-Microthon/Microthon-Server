package com.microthon.user.service;

import com.microthon.global.error.BusinessException;
import com.microthon.global.error.CommonErrorCode;
import com.microthon.user.dto.PasswordChangeRequest;
import com.microthon.user.entity.User;
import com.microthon.user.error.UserErrorCode;
import com.microthon.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import java.time.Clock;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/** 로그인한 사용자의 비밀번호 변경 */
@Service
@RequiredArgsConstructor
public class UserPasswordService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final Clock clock;

  @Transactional
  public void changePassword(Long userId, PasswordChangeRequest request) {
    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new BusinessException(CommonErrorCode.NOT_FOUND));
    if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
      throw new BusinessException(UserErrorCode.PASSWORD_MISMATCH);
    }
    user.changePassword(passwordEncoder.encode(request.newPassword()), LocalDateTime.now(clock));
  }
}
