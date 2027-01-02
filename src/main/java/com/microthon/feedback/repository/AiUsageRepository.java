package com.microthon.feedback.repository;

import com.microthon.feedback.entity.AiUsage;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface AiUsageRepository extends JpaRepository<AiUsage, Long> {

  /** 동시에 더해도 사용량이 빠지지 않도록 잠금 */
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select a from AiUsage a where a.contestId = :contestId")
  Optional<AiUsage> findByContestIdForUpdate(Long contestId);
}
