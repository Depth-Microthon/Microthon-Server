package com.microthon.auth.repository;

import com.microthon.auth.entity.LoginSession;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoginSessionRepository extends JpaRepository<LoginSession, Long> {

  Optional<LoginSession> findByTokenHash(String tokenHash);
}
