package com.microthon.user.repository;

import com.microthon.user.entity.User;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface UserRepository extends JpaRepository<User, Long> {

  Optional<User> findByEmail(String email);

  /** 로그인 실패 횟수를 정확히 세려고 잠금 */
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select u from User u where u.email = :email")
  Optional<User> findByEmailForUpdate(String email);

  /** 다른 사용자가 쓰는 닉네임인지 확인. 대소문자 무시 */
  boolean existsByNicknameIgnoreCaseAndIdNot(String nickname, Long id);
}
