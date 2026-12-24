package com.microthon.notification.config;

import com.microthon.notification.reader.NotificationRecipientReader;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Notification 패키지 설정
@Configuration
public class NotificationConfig {

  /**
   * 실제 사용자 조회 Reader가 등록되지 않은 경우 사용하는 기본 구현
   *
   * 사용자 조회가 불가능하므로 사용자 대상 이메일은 발송하지 않음
   * sendToEmail() 방식의 회원가입 인증 메일은 별도로 사용할 수 있음
   */
  @Bean
  @ConditionalOnMissingBean(NotificationRecipientReader.class)
  public NotificationRecipientReader defaultNotificationRecipientReader() {
    return userId -> java.util.Optional.empty();
  }
}
