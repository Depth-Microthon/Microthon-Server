package com.microthon.contest.service;

import com.microthon.contest.entity.Contest;
import com.microthon.contest.entity.ContestPart;
import com.microthon.contest.entity.EvaluationCriterion;
import com.microthon.contest.error.ContestErrorCode;
import com.microthon.contest.provided.ContestReader;
import com.microthon.contest.provided.ContestSummary;
import com.microthon.contest.provided.CriterionSummary;
import com.microthon.contest.repository.ContestPartRepository;
import com.microthon.contest.repository.ContestRepository;
import com.microthon.contest.repository.EvaluationCriterionRepository;
import com.microthon.global.error.BusinessException;
import com.microthon.global.type.Part;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ContestReaderImpl implements ContestReader {

  private final ContestRepository contestRepository;
  private final ContestPartRepository contestPartRepository;
  private final EvaluationCriterionRepository evaluationCriterionRepository;

  @Override
  public ContestSummary getContest(Long contestId) {
    Contest contest =
        contestRepository
            .findById(contestId)
            .orElseThrow(() -> new BusinessException(ContestErrorCode.CONTEST_NOT_FOUND));
    List<Part> parts =
        contestPartRepository.findByContestId(contestId).stream()
            .map(ContestPart::getPart)
            .sorted()
            .toList();
    return toSummary(contest, parts);
  }

  @Override
  public List<CriterionSummary> getCriteria(Long contestId) {
    return evaluationCriterionRepository.findByContestIdOrderBySortOrder(contestId).stream()
        .map(ContestReaderImpl::toSummary)
        .toList();
  }

  @Override
  public void assertHost(Long contestId, Long userId) {
    if (!contestRepository.existsByIdAndHostId(contestId, userId)) {
      throw new BusinessException(ContestErrorCode.CONTEST_NOT_FOUND);
    }
  }

  private static ContestSummary toSummary(Contest contest, List<Part> parts) {
    return new ContestSummary(
        contest.getId(),
        contest.getHostId(),
        contest.getName(),
        contest.getStatus(),
        contest.getOutputType(),
        contest.getDivision(),
        contest.getVisibility(),
        parts,
        contest.getMaxParticipants(),
        contest.getTeamMinSize(),
        contest.getTeamMaxSize(),
        contest.getRecruitStartAt(),
        contest.getRecruitEndAt(),
        contest.getMidCheckCount(),
        contest.getMidCheck1EndAt(),
        contest.getMidCheck2EndAt(),
        contest.getSubmitEndAt(),
        contest.getResultAnnounceAt());
  }

  private static CriterionSummary toSummary(EvaluationCriterion criterion) {
    return new CriterionSummary(
        criterion.getId(),
        criterion.getName(),
        criterion.getDescription(),
        criterion.getMaxScore(),
        criterion.getSortOrder());
  }
}
