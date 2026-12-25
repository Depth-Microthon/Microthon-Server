package com.microthon.auth.repository;

import com.microthon.auth.entity.EmailVerification;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmailVerificationRepository extends JpaRepository<EmailVerification, Long> {

  List<EmailVerification> findByEmailAndInvalidatedFalse(String email);
}
