package com.microthon.auth.repository;

import com.microthon.auth.entity.EmailVerification;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface EmailVerificationRepository extends JpaRepository<EmailVerification, Long> {

  List<EmailVerification> findByEmailAndInvalidatedFalse(String email);

  /** 지금 쓸 수 있는 코드. 틀린 횟수를 정확히 세려고 잠금 */
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  Optional<EmailVerification> findFirstByEmailAndInvalidatedFalseOrderByIdDesc(String email);
}
