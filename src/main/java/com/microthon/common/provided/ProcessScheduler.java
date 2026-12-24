package com.microthon.common.provided;

import com.microthon.global.type.Round;
import java.time.LocalDateTime;

/** 정해진 시각에 할 일을 예약. 부르는 쪽의 트랜잭션에 참여 */
public interface ProcessScheduler {

  /**
   * 모든 단계를 예약. 이미 예약한 단계와 시각이 지난 알림은 건너뜀
   *
   * @param round 회차가 없는 처리면 null
   * @param baseAt 기준 시각 (마감, 발표 등)
   */
  void schedule(ProcessType processType, Long contestId, Round round, LocalDateTime baseAt);

  /** 끝나지 않은 단계의 시각만 변경 */
  void reschedule(ProcessType processType, Long contestId, Round round, LocalDateTime baseAt);

  /** 끝나지 않은 단계를 모두 취소 */
  void cancelAll(Long contestId);

  /**
   * 모두 실패해 멈춘 단계부터 다시 실행
   *
   * @param round 회차가 없는 처리면 null
   * @return 다시 실행할 단계가 있었는지
   */
  boolean retry(ProcessType processType, Long contestId, Round round);
}
