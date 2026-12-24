package com.microthon.global.page;

import org.springframework.data.domain.Limit;

/**
 * 무한 스크롤 요청
 *
 * @param cursor 첫 요청이면 null
 * @param size 기본 20, 최대 100
 */
public record CursorRequest(String cursor, Integer size) {

  private static final int DEFAULT_SIZE = 20;
  private static final int MAX_SIZE = 100;

  public CursorRequest {
    cursor = cursor == null || cursor.isBlank() ? null : cursor;
    size = size == null ? DEFAULT_SIZE : Math.clamp(size, 1, MAX_SIZE);
  }

  /** 다음 묶음을 확인하려고 하나 더 조회 */
  public Limit limit() {
    return Limit.of(size + 1);
  }
}
