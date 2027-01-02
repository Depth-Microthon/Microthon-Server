package com.microthon.feedback.repository;

import com.microthon.feedback.entity.Feedback;
import com.microthon.feedback.enums.FeedbackStatus;
import com.microthon.global.type.Part;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

  /** 최종 리포트는 {@link Feedback#FINAL_REQUEST_KEY}로 조회 */
  Optional<Feedback> findByTeamIdAndRequestKey(Long teamId, String requestKey);

  /** 팀의 한 파트가 요청한 중간 피드백. 최근 요청부터 */
  List<Feedback> findByTeamIdAndPartOrderByRequestNoDesc(Long teamId, Part part);

  /** 사용한 횟수는 COMPLETED만 셈. 실패하거나 자료가 부족한 요청은 횟수에 넣지 않음 */
  int countByTeamIdAndPartAndStatus(Long teamId, Part part, FeedbackStatus status);

  /** 생성할 시각이 된 피드백. 오래 기다린 순서 */
  @Query("select f.id from Feedback f where f.nextAttemptAt <= :now order by f.nextAttemptAt, f.id")
  List<Long> findRunnableIds(LocalDateTime now, Limit limit);

  /** 두 작업이 같은 피드백을 동시에 시작하지 못하도록 잠금 */
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select f from Feedback f where f.id = :id")
  Optional<Feedback> findByIdForUpdate(Long id);
}
