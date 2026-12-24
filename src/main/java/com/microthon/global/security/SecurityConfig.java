package com.microthon.global.security;

import com.microthon.global.config.GlobalProperties;
import jakarta.servlet.DispatcherType;
import java.time.Clock;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import tools.jackson.databind.json.JsonMapper;

/** 경로별 로그인 설정. 여기에 없는 경로는 로그인 필요 */
@Configuration
public class SecurityConfig {

  private static final String API = "/api/v1";

  @Bean
  public SecurityFilterChain securityFilterChain(
      HttpSecurity http,
      ObjectProvider<LoginUserResolver> loginUserResolvers,
      JsonMapper jsonMapper,
      GlobalProperties properties,
      Clock clock,
      Environment environment)
      throws Exception {
    SecurityErrorHandler errorHandler = new SecurityErrorHandler(jsonMapper);
    boolean local = environment.acceptsProfiles(Profiles.of("local"));

    return http.cors(Customizer.withDefaults())
        // CSRF는 SameSite=Lax 쿠키와 CORS의 Origin 검사로 막음
        .csrf(AbstractHttpConfigurer::disable)
        .formLogin(AbstractHttpConfigurer::disable)
        .httpBasic(AbstractHttpConfigurer::disable)
        .logout(AbstractHttpConfigurer::disable)
        .requestCache(AbstractHttpConfigurer::disable)
        .sessionManagement(
            session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .exceptionHandling(exceptions ->
            exceptions.authenticationEntryPoint(errorHandler).accessDeniedHandler(errorHandler))
        .addFilterBefore(
            new LoginTokenFilter(loginUserResolvers), UsernamePasswordAuthenticationFilter.class)
        // 사용자별로 세려고 로그인 확인 뒤에 둠
        .addFilterAfter(
            new RequestLimitFilter(properties.requestLimitPerMinute(), clock, errorHandler),
            LoginTokenFilter.class)
        .authorizeHttpRequests(requests -> {
          requests.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll();
          requests
              .requestMatchers(
                  HttpMethod.POST,
                  API + "/auth/login",
                  API + "/auth/signup",
                  API + "/auth/email-verifications",
                  API + "/auth/email-verifications/confirm",
                  API + "/auth/password-reset",
                  API + "/auth/password-reset/{token}")
              .permitAll();
          // 하위 경로(신청자 표, 심사 화면)는 공개하지 않음
          requests
              .requestMatchers(
                  HttpMethod.GET,
                  API + "/auth/password-reset/{token}",
                  API + "/home",
                  API + "/contests",
                  API + "/contests/{contestId}",
                  API + "/meta/options",
                  "/actuator/health")
              .permitAll();
          if (local) {
            requests
                .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**")
                .permitAll();
          }
          // 운영자 확인 방법이 정해질 때까지 모두 거부
          requests.requestMatchers(API + "/admin/**").denyAll();
          requests.anyRequest().authenticated();
        })
        .build();
  }

  /** 비밀번호 해시 */
  @Bean
  public PasswordEncoder passwordEncoder() {
    return PasswordEncoderFactories.createDelegatingPasswordEncoder();
  }
}
