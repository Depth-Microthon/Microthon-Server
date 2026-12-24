package com.microthon.global.web;

import com.microthon.global.config.GlobalProperties;
import com.microthon.global.type.Round;
import java.util.List;
import java.util.Locale;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.http.HttpHeaders;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@EnableConfigurationProperties(GlobalProperties.class)
public class WebConfig implements WebMvcConfigurer {

  /** 경로의 {@code mid1}을 {@link Round}로 변환 */
  @Override
  public void addFormatters(FormatterRegistry registry) {
    registry.addConverter(
        String.class, Round.class, source -> Round.valueOf(source.toUpperCase(Locale.ROOT)));
  }

  /** 설정한 프론트엔드 주소만 허용 */
  @Bean
  public CorsConfigurationSource corsConfigurationSource(GlobalProperties properties) {
    CorsConfiguration configuration = new CorsConfiguration();
    configuration.setAllowedOrigins(properties.allowedOrigins());
    configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE"));
    configuration.setAllowedHeaders(List.of(HttpHeaders.CONTENT_TYPE));
    configuration.setAllowCredentials(true);
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/api/**", configuration);
    return source;
  }
}
