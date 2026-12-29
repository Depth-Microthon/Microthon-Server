package com.microthon.contest.provided;

import com.microthon.global.type.Part;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 다른 패키지에 공개하는 대회 정보. 준비 중인 대회는 입력하지 않은 항목이 null
 *
 * <p>상태 전환은 일정보다 조금 늦을 수 있으므로, 마감 판정은 status가 아니라 요청 시각과 일정으로 함
 *
 * @param parts 모집하는 파트. Part 선언 순서
 * @param recruitEndAt 모집 마감이자 대회 시작
 * @param midCheckCount 중간 점검 횟수. 0~2
 * @param midCheck1EndAt 중간 점검이 없으면 null
 * @param midCheck2EndAt 중간 점검이 2번이 아니면 null
 */
public record ContestSummary(
    Long contestId,
    Long hostId,
    String name,
    ContestStatus status,
    OutputType outputType,
    Division division,
    Visibility visibility,
    List<Part> parts,
    Integer maxParticipants,
    Integer teamMinSize,
    Integer teamMaxSize,
    LocalDateTime recruitStartAt,
    LocalDateTime recruitEndAt,
    int midCheckCount,
    LocalDateTime midCheck1EndAt,
    LocalDateTime midCheck2EndAt,
    LocalDateTime submitEndAt,
    LocalDateTime resultAnnounceAt) {}
