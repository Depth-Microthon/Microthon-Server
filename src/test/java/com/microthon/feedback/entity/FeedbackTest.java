package com.microthon.feedback.entity;

import static org.assertj.core.api.Assertions.assertThat;

import com.microthon.feedback.enums.FeedbackStatus;
import com.microthon.global.type.Part;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class FeedbackTest {

  private static final LocalDateTime NOW = LocalDateTime.of(2027, 1, 4, 18, 0);

  private final Feedback feedback = Feedback.createMid(1L, 2L, Part.SERVER, 1, 3L, NOW);

  @Test
  @DisplayName("접수하면 바로 생성할 수 있다")
  void runnableAfterCreate() {
    assertThat(feedback.getStatus()).isEqualTo(FeedbackStatus.GENERATING);
    assertThat(feedback.isRunnable(NOW)).isTrue();
  }

  @Test
  @DisplayName("중간 피드백은 파트와 순번으로, 최종 리포트는 팀마다 하나로 구분한다")
  void requestKey() {
    Feedback finalReport = Feedback.createFinal(1L, 2L, NOW);

    assertThat(feedback.getRequestKey()).isEqualTo("MID-SERVER-1");
    assertThat(finalReport.getRequestKey()).isEqualTo("FINAL");
    assertThat(finalReport.getPart()).isNull();
    assertThat(finalReport.getRequestNo()).isNull();
    assertThat(finalReport.getRequestedBy()).isNull();
  }

  @Test
  @DisplayName("끝난 피드백은 다시 시작할 수 없다")
  void notStartAfterFinish() {
    feedback.completeMid(feedback.start(NOW), null, "model", NOW);

    assertThat(feedback.start(NOW.plusDays(1))).isZero();
    assertThat(feedback.getStatus()).isEqualTo(FeedbackStatus.COMPLETED);
    assertThat(feedback.getAttemptCount()).isEqualTo(1);
    assertThat(feedback.getNextAttemptAt()).isNull();
  }

  @Test
  @DisplayName("생성 중에는 다시 시작할 수 없고, 10분 동안 끝나지 않으면 다시 시작할 수 있다")
  void notRunnableWhileRunning() {
    feedback.start(NOW);

    assertThat(feedback.isRunnable(NOW.plusMinutes(9))).isFalse();
    assertThat(feedback.start(NOW.plusMinutes(9))).isZero();
    assertThat(feedback.isRunnable(NOW.plusMinutes(10))).isTrue();
  }

  @Test
  @DisplayName("실패하면 5분 뒤 다시 시도하고, 네 번 실패하면 FAILED가 된다")
  void retryThenFail() {
    LocalDateTime time = NOW;
    for (int i = 1; i < Feedback.MAX_ATTEMPT_COUNT; i++) {
      feedback.fail(feedback.start(time), time);
      assertThat(feedback.getStatus()).isEqualTo(FeedbackStatus.GENERATING);
      assertThat(feedback.isRunnable(time.plusMinutes(4))).isFalse();
      time = time.plusMinutes(5);
      assertThat(feedback.isRunnable(time)).isTrue();
    }

    feedback.fail(feedback.start(time), time);

    assertThat(feedback.getStatus()).isEqualTo(FeedbackStatus.FAILED);
    assertThat(feedback.getNextAttemptAt()).isNull();
  }

  @Test
  @DisplayName("마지막 시도가 멈추면 다시 생성하지 않고 FAILED가 된다")
  void failWhenLastAttemptStopped() {
    LocalDateTime time = NOW;
    for (int i = 0; i < Feedback.MAX_ATTEMPT_COUNT; i++) {
      feedback.start(time);
      time = time.plusMinutes(10);
    }

    assertThat(feedback.start(time)).isZero();
    assertThat(feedback.getStatus()).isEqualTo(FeedbackStatus.FAILED);
  }

  @Test
  @DisplayName("늦게 끝난 이전 시도는 결과를 저장하지 않는다")
  void ignoreLateAttempt() {
    int first = feedback.start(NOW);
    int second = feedback.start(NOW.plusMinutes(10));

    assertThat(feedback.completeMid(first, null, "model", NOW.plusMinutes(11))).isFalse();
    assertThat(feedback.getStatus()).isEqualTo(FeedbackStatus.GENERATING);
    assertThat(feedback.completeMid(second, null, "model", NOW.plusMinutes(12))).isTrue();
    assertThat(feedback.getStatus()).isEqualTo(FeedbackStatus.COMPLETED);
  }

  @Test
  @DisplayName("자료가 부족하면 NO_DATA로 끝나고 다시 시도하지 않는다")
  void completeWithoutData() {
    feedback.completeWithoutData(feedback.start(NOW));

    assertThat(feedback.getStatus()).isEqualTo(FeedbackStatus.NO_DATA);
    assertThat(feedback.isRunnable(NOW.plusDays(1))).isFalse();
  }
}
