package com.microthon.global.page;

import java.util.List;
import java.util.function.Function;

/** 무한 스크롤 응답. 마지막이면 nextCursor는 null */
public record CursorPage<T>(List<T> items, boolean hasNext, String nextCursor) {

  /**
   * 조회 결과를 응답으로 변환
   *
   * @param rows {@link CursorRequest#limit()}으로 조회한 결과
   * @param toItem 응답 항목으로 바꾸는 함수
   * @param toCursor 커서 값을 꺼내는 함수
   */
  public static <R, T> CursorPage<T> of(
      List<R> rows, CursorRequest request, Function<R, T> toItem, Function<R, Object> toCursor) {
    boolean hasNext = rows.size() > request.size();
    List<R> page = hasNext ? rows.subList(0, request.size()) : rows;
    String nextCursor = hasNext ? CursorCodec.encode(toCursor.apply(page.getLast())) : null;
    return new CursorPage<>(page.stream().map(toItem).toList(), hasNext, nextCursor);
  }
}
