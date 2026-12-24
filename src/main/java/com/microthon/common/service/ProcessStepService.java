package com.microthon.common.service;

import com.microthon.common.entity.ProcessStep;
import com.microthon.common.repository.ProcessGroupRow;
import com.microthon.common.repository.ProcessStepRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.OptionalInt;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 단계의 상태 변경. 메서드마다 따로 커밋 */
@Service
@Transactional
@RequiredArgsConstructor
public class ProcessStepService {

  private final ProcessStepRepository processStepRepository;
  private final Clock clock;

  @Transactional(readOnly = true)
  public List<ProcessGroupRow> searchRunnableGroups() {
    LocalDateTime now = LocalDateTime.now(clock);
    return processStepRepository.findRunnableGroups(
        now,
        ProcessStep.MAX_ATTEMPT_COUNT,
        now.minus(ProcessStep.RETRY_INTERVAL),
        now.minus(ProcessStep.RUNNING_TIMEOUT));
  }

  /** 단계 번호 순서 */
  @Transactional(readOnly = true)
  public List<ProcessStep> searchSteps(ProcessGroupRow group) {
    return processStepRepository
        .findByProcessTypeAndContestIdOrderByStepNo(group.processType(), group.contestId())
        .stream()
        .filter(step -> step.getRound() == group.round())
        .toList();
  }

  /**
   * 단계를 잠그고 실행 중으로 변경. 여러 서버 중 한 곳만 성공
   *
   * @return 시도 횟수. 실행할 수 없으면 빈 값
   */
  public OptionalInt start(Long stepId) {
    LocalDateTime now = LocalDateTime.now(clock);
    return processStepRepository
        .findByIdForUpdate(stepId)
        .filter(step -> step.isRunnable(now))
        .map(step -> {
          step.start(now);
          return OptionalInt.of(step.getAttemptCount());
        })
        .orElseGet(OptionalInt::empty);
  }

  public void complete(Long stepId, int attempt) {
    processStepRepository.findByIdForUpdate(stepId).ifPresent(step -> step.complete(attempt));
  }

  /**
   * @return 재시도까지 모두 실패했는지
   */
  public boolean fail(Long stepId, int attempt, String message) {
    return processStepRepository
        .findByIdForUpdate(stepId)
        .map(step -> {
          boolean exhaustedBefore = step.isExhausted();
          step.fail(attempt, message);
          return !exhaustedBefore && step.isExhausted();
        })
        .orElse(false);
  }

  /** 기준 시각이 지난 알림을 취소 */
  public void cancel(Long stepId) {
    processStepRepository
        .findByIdForUpdate(stepId)
        .filter(step -> !step.isExhausted())
        .ifPresent(ProcessStep::cancel);
  }
}
