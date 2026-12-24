package com.microthon.common.provided;

import com.microthon.global.type.Round;
import java.time.LocalDateTime;

/**
 * 실행할 단계의 정보
 *
 * @param round 회차가 없는 처리면 null
 * @param baseAt 기준 시각 (마감, 발표 등)
 */
public record ProcessStepContext(Long contestId, Round round, LocalDateTime baseAt) {}
