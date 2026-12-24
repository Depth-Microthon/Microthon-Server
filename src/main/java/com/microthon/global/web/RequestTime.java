package com.microthon.global.web;

import java.time.Clock;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

/** 마감 판정에 쓰는 시각 */
@Component
@RequiredArgsConstructor
public class RequestTime {

  private final Clock clock;

  /** 요청을 받은 시각. 요청 밖에서는 현재 시각 */
  public LocalDateTime receivedAt() {
    RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
    if (attributes != null
        && attributes.getAttribute(RequestTimeFilter.ATTRIBUTE, RequestAttributes.SCOPE_REQUEST)
            instanceof LocalDateTime receivedAt) {
      return receivedAt;
    }
    return LocalDateTime.now(clock);
  }
}
