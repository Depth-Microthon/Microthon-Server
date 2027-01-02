package com.microthon.contest.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.microthon.contest.entity.Contest;
import com.microthon.contest.entity.ContestPart;
import com.microthon.contest.entity.EvaluationCriterion;
import com.microthon.contest.entity.TemplateType;
import com.microthon.contest.error.ContestErrorCode;
import com.microthon.contest.provided.ContestStatus;
import com.microthon.contest.provided.ContestSummary;
import com.microthon.contest.provided.CriterionSummary;
import com.microthon.contest.repository.ContestPartRepository;
import com.microthon.contest.repository.ContestRepository;
import com.microthon.contest.repository.EvaluationCriterionRepository;
import com.microthon.global.error.BusinessException;
import com.microthon.global.type.Part;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ContestReaderImplTest {

  private static final Long CONTEST_ID = 1L;
  private static final Long HOST_ID = 10L;

  @Mock private ContestRepository contestRepository;
  @Mock private ContestPartRepository contestPartRepository;
  @Mock private EvaluationCriterionRepository evaluationCriterionRepository;

  @InjectMocks private ContestReaderImpl contestReader;

  @Test
  @DisplayName("대회 정보를 조회하면 파트가 선언 순서로 정렬된다")
  void getsContestWithSortedParts() {
    when(contestRepository.findById(CONTEST_ID))
        .thenReturn(Optional.of(Contest.createDraft(HOST_ID, TemplateType.HACKATHON)));
    when(contestPartRepository.findByContestId(CONTEST_ID))
        .thenReturn(
            List.of(
                ContestPart.create(CONTEST_ID, Part.SERVER, 2),
                ContestPart.create(CONTEST_ID, Part.PLANNING, null)));

    ContestSummary contest = contestReader.getContest(CONTEST_ID);

    assertThat(contest.hostId()).isEqualTo(HOST_ID);
    assertThat(contest.status()).isEqualTo(ContestStatus.DRAFT);
    assertThat(contest.teamMinSize()).isEqualTo(2);
    assertThat(contest.parts()).containsExactly(Part.PLANNING, Part.SERVER);
  }

  @Test
  @DisplayName("없는 대회를 조회하면 예외가 발생한다")
  void failsWhenContestDoesNotExist() {
    when(contestRepository.findById(CONTEST_ID)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> contestReader.getContest(CONTEST_ID))
        .isInstanceOfSatisfying(
            BusinessException.class,
            e -> assertThat(e.getErrorCode()).isEqualTo(ContestErrorCode.CONTEST_NOT_FOUND));
  }

  @Test
  @DisplayName("평가 기준을 조회한다")
  void getsCriteria() {
    when(evaluationCriterionRepository.findByContestIdOrderBySortOrder(CONTEST_ID))
        .thenReturn(List.of(EvaluationCriterion.create(CONTEST_ID, "완성도", "끝까지 동작하는지", 30, 1)));

    assertThat(contestReader.getCriteria(CONTEST_ID))
        .containsExactly(new CriterionSummary(null, "완성도", "끝까지 동작하는지", 30, 1));
  }

  @Test
  @DisplayName("주최자면 통과한다")
  void passesWhenUserIsHost() {
    when(contestRepository.existsByIdAndHostId(CONTEST_ID, HOST_ID)).thenReturn(true);

    assertThatCode(() -> contestReader.assertHost(CONTEST_ID, HOST_ID)).doesNotThrowAnyException();
  }

  @Test
  @DisplayName("주최자가 아니면 없는 대회와 같은 오류가 발생한다")
  void failsWhenUserIsNotHost() {
    when(contestRepository.existsByIdAndHostId(CONTEST_ID, 99L)).thenReturn(false);

    assertThatThrownBy(() -> contestReader.assertHost(CONTEST_ID, 99L))
        .isInstanceOfSatisfying(
            BusinessException.class,
            e -> assertThat(e.getErrorCode()).isEqualTo(ContestErrorCode.CONTEST_NOT_FOUND));
  }
}
