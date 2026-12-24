package com.microthon.common.service;

import com.microthon.common.entity.ProcessStep;
import com.microthon.common.provided.ProcessScheduler;
import com.microthon.common.provided.ProcessStepHandler;
import com.microthon.common.provided.ProcessType;
import com.microthon.common.repository.ProcessStepRepository;
import com.microthon.global.type.Round;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class ProcessSchedulerImpl implements ProcessScheduler {

  private final ProcessStepRepository processStepRepository;
  private final ProcessStepHandlers processStepHandlers;
  private final Clock clock;

  @Override
  public void schedule(ProcessType processType, Long contestId, Round round, LocalDateTime baseAt) {
    Map<Integer, ProcessStep> steps = findSteps(processType, contestId, round);
    getHandlers(processType).stream()
        .filter(handler -> !steps.containsKey(handler.stepNo()))
        .forEach(handler -> create(handler, contestId, round, baseAt));
  }

  @Override
  public void reschedule(
      ProcessType processType, Long contestId, Round round, LocalDateTime baseAt) {
    Map<Integer, ProcessStep> steps = findSteps(processType, contestId, round);
    for (ProcessStepHandler handler : getHandlers(processType)) {
      ProcessStep step = steps.get(handler.stepNo());
      if (step == null) {
        // 시각이 지나 빠졌던 알림이 새 일정에서는 필요할 수 있음
        create(handler, contestId, round, baseAt);
      } else if (step.isWaiting() && isTooLate(handler, baseAt)) {
        processStepRepository.delete(step);
      } else if (step.isWaiting()) {
        step.reschedule(baseAt.minus(handler.beforeBase()));
      }
    }
  }

  @Override
  public void cancelAll(Long contestId) {
    lockSteps(contestId).forEach(ProcessStep::cancel);
  }

  @Override
  public boolean retry(ProcessType processType, Long contestId, Round round) {
    List<ProcessStep> exhausted =
        findSteps(processType, contestId, round).values().stream()
            .filter(ProcessStep::isExhausted)
            .toList();
    exhausted.forEach(ProcessStep::reset);
    return !exhausted.isEmpty();
  }

  private void create(
      ProcessStepHandler handler, Long contestId, Round round, LocalDateTime baseAt) {
    if (isTooLate(handler, baseAt)) {
      return;
    }
    processStepRepository.save(
        ProcessStep.create(
            handler.processType(),
            contestId,
            round,
            handler.stepNo(),
            baseAt.minus(handler.beforeBase())));
  }

  /** 보낼 시각이 이미 지난 알림인지 확인 */
  private boolean isTooLate(ProcessStepHandler handler, LocalDateTime baseAt) {
    return handler.independent()
        && baseAt.minus(handler.beforeBase()).isBefore(LocalDateTime.now(clock));
  }

  private List<ProcessStepHandler> getHandlers(ProcessType processType) {
    List<ProcessStepHandler> handlers = processStepHandlers.getHandlers(processType);
    if (handlers.isEmpty()) {
      log.warn("{}을(를) 처리할 ProcessStepHandler가 없어 예약하지 않았습니다", processType);
    }
    return handlers;
  }

  private Map<Integer, ProcessStep> findSteps(
      ProcessType processType, Long contestId, Round round) {
    return lockSteps(contestId).stream()
        .filter(step -> step.getProcessType() == processType && step.getRound() == round)
        .collect(Collectors.toMap(ProcessStep::getStepNo, Function.identity()));
  }

  private List<ProcessStep> lockSteps(Long contestId) {
    List<Long> ids = processStepRepository.findIdsByContestId(contestId);
    return ids.isEmpty() ? List.of() : processStepRepository.findByIdsForUpdate(ids);
  }
}
