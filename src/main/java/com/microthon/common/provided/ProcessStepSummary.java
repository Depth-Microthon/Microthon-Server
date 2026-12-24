package com.microthon.common.provided;

import com.microthon.global.type.Round;
import java.time.LocalDateTime;

/**
 * 처리 단계의 상태
 *
 * @param round 회차가 없는 처리면 null
 * @param lastAttemptAt 실행한 적이 없으면 null
 */
public record ProcessStepSummary(
    ProcessType processType,
    Round round,
    int stepNo,
    StepStatus status,
    LocalDateTime scheduledAt,
    int attemptCount,
    LocalDateTime lastAttemptAt) {}
