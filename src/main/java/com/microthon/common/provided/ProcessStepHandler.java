package com.microthon.common.provided;

import java.time.Duration;

/** 처리의 한 단계. 각 패키지가 구현하고 common이 실행 */
public interface ProcessStepHandler {

  ProcessType processType();

  /** 1부터 시작. 같은 처리 안에서 겹치면 안 됨 */
  int stepNo();

  /** 단계에서 할 일. 여러 번 실행해도 결과가 같고 10분 안에 끝나야 함. 트랜잭션 없이 호출되며, 예외를 던지면 5분 간격으로 3번 재시도 */
  void handle(ProcessStepContext context);

  /** 기준 시각보다 얼마나 먼저 실행할지 */
  default Duration beforeBase() {
    return Duration.ZERO;
  }

  /** true면 앞 단계를 기다리지 않고, 기준 시각이 지나면 실행하지 않음 (마감 전 알림용) */
  default boolean independent() {
    return false;
  }

  /** 재시도까지 모두 실패했을 때 한 번 호출 */
  default void onRetryExhausted(ProcessStepContext context) {}
}
