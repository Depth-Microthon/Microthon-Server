package com.microthon.global.config;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** 현재 시각 설정. {@code LocalDateTime.now(clock)}으로 사용 */
@Configuration
public class TimeConfig {

  /** 한국 시간. DB와 맞도록 초 단위로 자름 */
  @Bean
  public Clock clock() {
    return Clock.tickSeconds(ZoneId.of("Asia/Seoul"));
  }
}
