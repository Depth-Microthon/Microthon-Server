package com.microthon.global.security;

import java.util.Optional;

/** 토큰으로 사용자 조회. auth 패키지가 구현 */
public interface LoginUserResolver {

  /** 없거나 만료된 토큰이면 빈 값 */
  Optional<LoginUser> resolve(String token);
}
