package com.microthon.global.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/** 비동기와 예약 작업 설정 */
@Configuration
@EnableAsync
@EnableScheduling
public class AsyncConfig {}
