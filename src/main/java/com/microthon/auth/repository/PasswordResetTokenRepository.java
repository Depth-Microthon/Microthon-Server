package com.microthon.auth.repository;

import com.microthon.auth.entity.PasswordResetToken;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

  List<PasswordResetToken> findByEmailAndInvalidatedFalse(String email);

  Optional<PasswordResetToken> findByTokenHash(String tokenHash);

  /** 같은 링크를 동시에 두 번 쓰지 못하도록 잠금 */
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select t from PasswordResetToken t where t.tokenHash = :tokenHash")
  Optional<PasswordResetToken> findByTokenHashForUpdate(String tokenHash);
}
