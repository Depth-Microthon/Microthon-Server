package com.microthon.user.provided;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/** 사용자 조회 */
public interface UserReader {

  /** 없는 사용자면 예외. 탈퇴한 사용자도 조회됨 */
  UserSummary getUser(Long userId);

  /** 없는 사용자는 결과에서 빠짐. 순서는 보장하지 않음 */
  List<UserSummary> getUsers(Collection<Long> userIds);

  /** 소문자로 정리한 이메일로 조회. 탈퇴한 사용자도 조회됨 */
  Optional<UserSummary> findByEmail(String email);
}
