package com.microthon.user.provided;

import java.time.LocalDateTime;

/** 사용자 변경 */
public interface UserFacade {

  /** 필수 약관에 모두 동의한 사용자를 만들고 ID를 돌려줌 */
  Long createUser(String email, String passwordHash, boolean marketingAgreed, LocalDateTime now);

  /** 비밀번호가 맞으면 사용자 ID를 돌려줌. 틀리면 실패 횟수를 늘리고 예외 */
  Long checkLogin(String email, String password, LocalDateTime now);

  /** 새 비밀번호를 저장하고 로그인 잠금도 풂 */
  void resetPassword(Long userId, String passwordHash, LocalDateTime now);
}
