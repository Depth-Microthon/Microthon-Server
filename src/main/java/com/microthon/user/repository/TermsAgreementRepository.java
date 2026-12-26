package com.microthon.user.repository;

import com.microthon.user.entity.TermsAgreement;
import com.microthon.user.entity.TermsType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TermsAgreementRepository extends JpaRepository<TermsAgreement, Long> {

  Optional<TermsAgreement> findByUserIdAndTermsType(Long userId, TermsType termsType);
}
