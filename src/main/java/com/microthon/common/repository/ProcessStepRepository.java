package com.microthon.common.repository;

import com.microthon.common.entity.ProcessStep;
import com.microthon.common.provided.ProcessType;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface ProcessStepRepository extends JpaRepository<ProcessStep, Long> {

  List<ProcessStep> findByContestId(Long contestId);

  List<ProcessStep> findByProcessTypeAndContestIdOrderByStepNo(
      ProcessType processType, Long contestId);

  @Query("select s.id from ProcessStep s where s.contestId = :contestId")
  List<Long> findIdsByContestId(Long contestId);

  /** 단계를 잠그고 조회. contestId로 잠그면 교착 상태가 생기므로 ID로 잠금 */
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select s from ProcessStep s where s.id in :ids order by s.id")
  List<ProcessStep> findByIdsForUpdate(List<Long> ids);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select s from ProcessStep s where s.id = :id")
  Optional<ProcessStep> findByIdForUpdate(Long id);

  /** 지금 실행할 단계가 있는 묶음 */
  @Query(
      """
      select new com.microthon.common.repository.ProcessGroupRow(s.processType, s.contestId, s.round)
      from ProcessStep s
      where (s.status = PENDING and s.scheduledAt <= :now)
         or (s.status = FAILED and s.attemptCount < :maxAttemptCount and s.lastAttemptAt <= :retryBefore)
         or (s.status = RUNNING and s.lastAttemptAt <= :stuckBefore)
      group by s.processType, s.contestId, s.round
      order by min(s.scheduledAt)
      """)
  List<ProcessGroupRow> findRunnableGroups(
      LocalDateTime now, int maxAttemptCount, LocalDateTime retryBefore, LocalDateTime stuckBefore);
}
