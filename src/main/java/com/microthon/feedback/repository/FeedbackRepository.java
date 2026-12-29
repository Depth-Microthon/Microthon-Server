package com.microthon.feedback.repository;

import com.microthon.feedback.entity.Feedback;
import com.microthon.global.type.Round;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

  Optional<Feedback> findByTeamIdAndRound(Long teamId, Round round);

  /** 생성할 시각이 된 피드백. 오래 기다린 순서 */
  @Query("select f.id from Feedback f where f.nextAttemptAt <= :now order by f.nextAttemptAt, f.id")
  List<Long> findRunnableIds(LocalDateTime now, Limit limit);

  /** 두 작업이 같은 피드백을 동시에 시작하지 못하도록 잠금 */
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select f from Feedback f where f.id = :id")
  Optional<Feedback> findByIdForUpdate(Long id);
}
