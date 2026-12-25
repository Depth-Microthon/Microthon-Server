package com.microthon.auth.repository;

import com.microthon.auth.entity.MailPurpose;
import com.microthon.auth.entity.MailSendQuota;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface MailSendQuotaRepository extends JpaRepository<MailSendQuota, Long> {

  /** 가장 최근 발송 기록. 동시에 보내지 못하도록 잠금 */
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  Optional<MailSendQuota> findFirstByEmailAndPurposeOrderBySendDateDesc(
      String email, MailPurpose purpose);
}
