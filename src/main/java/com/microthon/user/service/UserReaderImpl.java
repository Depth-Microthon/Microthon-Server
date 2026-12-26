package com.microthon.user.service;

import com.microthon.global.error.BusinessException;
import com.microthon.global.error.CommonErrorCode;
import com.microthon.user.entity.User;
import com.microthon.user.entity.UserStatus;
import com.microthon.user.provided.UserReader;
import com.microthon.user.provided.UserSummary;
import com.microthon.user.repository.UserRepository;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class UserReaderImpl implements UserReader {

  private final UserRepository userRepository;

  @Override
  public UserSummary getUser(Long userId) {
    return userRepository
        .findById(userId)
        .map(UserReaderImpl::toSummary)
        .orElseThrow(() -> new BusinessException(CommonErrorCode.NOT_FOUND));
  }

  @Override
  public List<UserSummary> getUsers(Collection<Long> userIds) {
    return userRepository.findAllById(userIds).stream().map(UserReaderImpl::toSummary).toList();
  }

  @Override
  public Optional<UserSummary> findByEmail(String email) {
    return userRepository.findByEmail(email).map(UserReaderImpl::toSummary);
  }

  private static UserSummary toSummary(User user) {
    return new UserSummary(
        user.getId(),
        user.getEmail(),
        user.getNickname(),
        user.getBio(),
        user.isProfileCompleted(),
        user.getStatus() == UserStatus.ACTIVE);
  }
}
