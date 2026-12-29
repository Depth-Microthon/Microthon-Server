package com.microthon.feedback.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.microthon.feedback.entity.Feedback;
import com.microthon.feedback.entity.FeedbackPart;
import com.microthon.feedback.result.FinalReportResult;
import com.microthon.feedback.result.PartFeedbackResult;
import com.microthon.global.type.Part;
import com.microthon.global.type.Round;
import jakarta.persistence.EntityManager;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Limit;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class FeedbackRepositoryTest {

  private static final LocalDateTime NOW = LocalDateTime.of(2027, 1, 4, 18, 0);

  private static final PartFeedbackResult PART_RESULT =
      new PartFeedbackResult(
          Part.SERVER,
          List.of("API 이름이 일관됩니다"),
          List.of(new PartFeedbackResult.Improvement("테스트가 없습니다", "핵심 기능부터 추가해보세요")),
          "로그인 API 테스트 작성");

  @Autowired private FeedbackRepository feedbackRepository;
  @Autowired private FeedbackPartRepository feedbackPartRepository;
  @Autowired private EntityManager entityManager;

  @Test
  @DisplayName("최종 리포트를 JSON으로 저장하고 그대로 읽는다")
  void saveFinalReport() {
    FinalReportResult report =
        new FinalReportResult(
            List.of(new FinalReportResult.Criterion("완성도", "핵심 화면이 이어집니다")),
            new FinalReportResult.ServiceSummary(List.of("주제가 분명합니다"), List.of("안내가 부족합니다")),
            List.of(PART_RESULT),
            List.of(new FinalReportResult.Change("테스트 부족", "추가됨", "test 폴더")),
            List.of(new FinalReportResult.NextChallenge("배포 자동화", null)));
    Feedback feedback = Feedback.create(1L, 100L, Round.FINAL, NOW);
    feedback.complete(feedback.start(NOW), report, "test-model", NOW);
    feedbackRepository.save(feedback);
    flushAndClear();

    Feedback found = feedbackRepository.findByTeamIdAndRound(100L, Round.FINAL).orElseThrow();

    assertThat(found.getResultJson()).isEqualTo(report);
  }

  @Test
  @DisplayName("파트별 피드백을 JSON으로 저장하고 그대로 읽는다")
  void savePartFeedback() {
    Feedback feedback = feedbackRepository.save(Feedback.create(1L, 101L, Round.MID1, NOW));
    feedbackPartRepository.save(FeedbackPart.completed(feedback.getId(), Part.SERVER, PART_RESULT));
    feedbackPartRepository.save(FeedbackPart.noReadableLink(feedback.getId(), Part.DESIGN));
    flushAndClear();

    assertThat(feedbackPartRepository.findByFeedbackId(feedback.getId()))
        .extracting(FeedbackPart::getResultJson)
        .containsExactlyInAnyOrder(PART_RESULT, null);
  }

  @Test
  @DisplayName("같은 팀과 회차로 두 번 접수할 수 없다")
  void rejectDuplicate() {
    feedbackRepository.saveAndFlush(Feedback.create(1L, 102L, Round.MID1, NOW));

    assertThatThrownBy(
            () -> feedbackRepository.saveAndFlush(Feedback.create(1L, 102L, Round.MID1, NOW)))
        .isInstanceOf(DataIntegrityViolationException.class);
  }

  @Test
  @DisplayName("생성할 시각이 된 피드백만 찾는다")
  void findRunnableIds() {
    Feedback waiting = feedbackRepository.save(Feedback.create(1L, 103L, Round.MID1, NOW));
    Feedback running = feedbackRepository.save(Feedback.create(1L, 104L, Round.MID1, NOW));
    running.start(NOW);
    flushAndClear();

    assertThat(feedbackRepository.findRunnableIds(NOW, Limit.of(100)))
        .contains(waiting.getId())
        .doesNotContain(running.getId());
  }

  private void flushAndClear() {
    entityManager.flush();
    entityManager.clear();
  }
}
