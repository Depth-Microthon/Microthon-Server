package com.microthon.global.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * microthon.global 설정
 *
 * @param allowedOrigins 허용할 프론트엔드 주소
 * @param cookieSecure 세션 쿠키를 HTTPS에서만 보낼지
 * @param localLoginEnabled 개발용 로그인을 켤지
 * @param requestLimitPerMinute 1분 동안 허용할 요청 수
 */
@ConfigurationProperties("microthon.global")
public record GlobalProperties(
    @DefaultValue List<String> allowedOrigins,
    @DefaultValue("true") boolean cookieSecure,
    @DefaultValue("false") boolean localLoginEnabled,
    @DefaultValue("60") int requestLimitPerMinute) {}
