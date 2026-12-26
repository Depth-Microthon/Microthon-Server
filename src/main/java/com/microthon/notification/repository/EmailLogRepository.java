
package com.microthon.notification.repository;

import com.microthon.notification.entity.EmailLog;
import com.microthon.notification.enums.NotificationType;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

// 이메일 발송 이력 Repository
public interface EmailLogRepository extends JpaRepository<EmailLog, Long> {

  // 중복 발송 방지 키 존재 여부 확인
  boolean existsByDedupKey(String dedupKey);

  /**
   * 재시도 대상 이메일 조회
   *
   * - 발송 실패
   * - 재시도 횟수 0회
   * - 재시도 제외 유형이 아닐 것
   * - 마지막 발송 시각이 10분 이상 경과
   */
  List<EmailLog>
  findTop100BySucceededFalseAndRetryCountAndTypeNotInAndSentAtLessThanEqualOrderBySentAtAsc(
    Integer retryCount,
    Collection<NotificationType> excludedTypes,
    LocalDateTime cutoff
  );

  /**
   * 재시도 처리 전 해당 이메일 기록을 잠금
   *
   * 여러 서버가 동시에 같은 이메일을 재시도하는 상황을 방지
   */
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("""
        SELECT e
        FROM EmailLog e
        WHERE e.id = :id
        """)
  Optional<EmailLog> findByIdForUpdate(@Param("id") Long id);
}
