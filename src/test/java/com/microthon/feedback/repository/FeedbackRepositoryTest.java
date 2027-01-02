package com.microthon.feedback.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.microthon.feedback.entity.Feedback;
import com.microthon.feedback.entity.LinkReadResult;
import com.microthon.feedback.enums.FeedbackStatus;
import com.microthon.feedback.result.FinalReportResult;
import com.microthon.feedback.result.PartFeedbackResult;
import com.microthon.global.link.LinkContent;
import com.microthon.global.type.Part;
import com.microthon.global.type.ReadStatus;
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
  @Autowired private LinkReadResultRepository linkReadResultRepository;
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
    Feedback feedback = Feedback.createFinal(1L, 100L, NOW);
    feedback.completeFinal(feedback.start(NOW), report, "test-model", NOW);
    feedbackRepository.save(feedback);
    flushAndClear();

    Feedback found =
        feedbackRepository
            .findByTeamIdAndRequestKey(100L, Feedback.FINAL_REQUEST_KEY)
            .orElseThrow();

    assertThat(found.getFinalResultJson()).isEqualTo(report);
  }

  @Test
  @DisplayName("중간 피드백을 JSON으로 저장하고 최근 요청부터 읽는다")
  void savePartFeedback() {
    Feedback first = Feedback.createMid(1L, 101L, Part.SERVER, 1, 10L, NOW);
    first.completeMid(first.start(NOW), PART_RESULT, "test-model", NOW);
    feedbackRepository.save(first);
    feedbackRepository.save(Feedback.createMid(1L, 101L, Part.SERVER, 2, 11L, NOW));
    feedbackRepository.save(Feedback.createMid(1L, 101L, Part.DESIGN, 1, 12L, NOW));
    flushAndClear();

    List<Feedback> found =
        feedbackRepository.findByTeamIdAndPartOrderByRequestNoDesc(101L, Part.SERVER);

    assertThat(found).extracting(Feedback::getRequestNo).containsExactly(2, 1);
    assertThat(found.get(1).getPartResultJson()).isEqualTo(PART_RESULT);
  }

  @Test
  @DisplayName("생성에 성공한 요청만 횟수로 센다")
  void countCompleted() {
    Feedback completed = Feedback.createMid(1L, 102L, Part.SERVER, 1, 10L, NOW);
    completed.completeMid(completed.start(NOW), PART_RESULT, "test-model", NOW);
    Feedback noData = Feedback.createMid(1L, 102L, Part.SERVER, 2, 10L, NOW);
    noData.completeWithoutData(noData.start(NOW));
    Feedback generating = Feedback.createMid(1L, 102L, Part.SERVER, 3, 10L, NOW);
    feedbackRepository.saveAll(List.of(completed, noData, generating));
    flushAndClear();

    assertThat(
            feedbackRepository.countByTeamIdAndPartAndStatus(
                102L, Part.SERVER, FeedbackStatus.COMPLETED))
        .isEqualTo(1);
  }

  @Test
  @DisplayName("같은 파트의 같은 순번으로 두 번 접수할 수 없다")
  void rejectDuplicateMid() {
    feedbackRepository.saveAndFlush(Feedback.createMid(1L, 105L, Part.SERVER, 1, 10L, NOW));

    assertThatThrownBy(() ->
            feedbackRepository.saveAndFlush(Feedback.createMid(1L, 105L, Part.SERVER, 1, 11L, NOW)))
        .isInstanceOf(DataIntegrityViolationException.class);
  }

  @Test
  @DisplayName("최종 리포트는 팀마다 하나만 접수할 수 있다")
  void rejectDuplicateFinal() {
    feedbackRepository.saveAndFlush(Feedback.createFinal(1L, 106L, NOW));

    assertThatThrownBy(() -> feedbackRepository.saveAndFlush(Feedback.createFinal(1L, 106L, NOW)))
        .isInstanceOf(DataIntegrityViolationException.class);
  }

  @Test
  @DisplayName("링크는 읽기 전에 저장하고, 읽은 뒤 결과를 기록한다")
  void saveLinkBeforeRead() {
    LinkReadResult link =
        linkReadResultRepository.saveAndFlush(
            LinkReadResult.create(107L, 1L, "https://github.com/team/repo", null));
    assertThat(link.getReadStatus()).isNull();

    link.recordRead(LinkContent.ofText("내용", false), NOW);
    flushAndClear();

    LinkReadResult found = linkReadResultRepository.findByFeedbackId(107L).getFirst();
    assertThat(found.getUrl()).isEqualTo("https://github.com/team/repo");
    assertThat(found.getReadStatus()).isEqualTo(ReadStatus.READ);
    assertThat(found.getReadLength()).isEqualTo(2);
  }

  @Test
  @DisplayName("생성할 시각이 된 피드백만 찾는다")
  void findRunnableIds() {
    Feedback waiting = feedbackRepository.save(Feedback.createFinal(1L, 103L, NOW));
    Feedback running = feedbackRepository.save(Feedback.createFinal(1L, 104L, NOW));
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
