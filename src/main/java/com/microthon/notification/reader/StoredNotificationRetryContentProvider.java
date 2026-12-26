package com.microthon.notification.reader;

import com.microthon.notification.dto.RetryEmailContent;
import com.microthon.notification.entity.EmailLog;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class StoredNotificationRetryContentProvider
  implements NotificationRetryContentProvider {

  private final ObjectMapper objectMapper;

  @Override
  public Optional<RetryEmailContent> rebuild(EmailLog emailLog) {

    String paramsJson = emailLog.getTemplateParamsJson();

    if (paramsJson == null || paramsJson.isBlank()) {
      return Optional.empty();
    }

    try {
      Map<String, Object> params = objectMapper.readValue(
        paramsJson,
        new TypeReference<Map<String, Object>>() {}
      );

      return Optional.of(
        new RetryEmailContent(
          emailLog.getRecipientEmail(),
          params
        )
      );

    } catch (Exception e) {
      throw new IllegalStateException(
        "이메일 재시도 데이터를 복원하지 못했습니다.",
        e
      );
    }
  }
}
