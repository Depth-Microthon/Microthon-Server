package com.microthon.common.service;

import com.microthon.common.entity.ProcessStep;
import com.microthon.common.provided.ProcessStepReader;
import com.microthon.common.provided.ProcessStepSummary;
import com.microthon.common.repository.ProcessStepRepository;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ProcessStepReaderImpl implements ProcessStepReader {

  private static final Comparator<ProcessStep> ORDER =
      Comparator.comparing(ProcessStep::getProcessType)
          .thenComparing(ProcessStep::getRound, Comparator.nullsFirst(Comparator.naturalOrder()))
          .thenComparing(ProcessStep::getStepNo);

  private final ProcessStepRepository processStepRepository;

  @Override
  public List<ProcessStepSummary> getSteps(Long contestId) {
    // DB에서는 Enum이 이름순으로 정렬되므로 여기서 정렬
    return processStepRepository.findByContestId(contestId).stream()
        .sorted(ORDER)
        .map(ProcessStepReaderImpl::toSummary)
        .toList();
  }

  private static ProcessStepSummary toSummary(ProcessStep step) {
    return new ProcessStepSummary(
        step.getProcessType(),
        step.getRound(),
        step.getStepNo(),
        step.getStatus(),
        step.getScheduledAt(),
        step.getAttemptCount(),
        step.getLastAttemptAt());
  }
}
