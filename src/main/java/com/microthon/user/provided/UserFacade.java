package com.microthon.user.provided;

import java.time.LocalDateTime;

/** 사용자 변경 */
public interface UserFacade {

  /** 필수 약관에 모두 동의한 사용자를 만들고 ID를 돌려줌 */
  Long createUser(String email, String passwordHash, boolean marketingAgreed, LocalDateTime now);
}
