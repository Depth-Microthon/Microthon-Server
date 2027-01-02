package com.microthon.feedback.result;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import tools.jackson.databind.json.JsonMapper;

/** 파트별 피드백을 JSON 컬럼에 저장 */
@Converter
public class PartFeedbackResultConverter implements AttributeConverter<PartFeedbackResult, String> {

  private static final JsonMapper JSON_MAPPER = JsonMapper.builder().build();

  @Override
  public String convertToDatabaseColumn(PartFeedbackResult result) {
    return result == null ? null : JSON_MAPPER.writeValueAsString(result);
  }

  @Override
  public PartFeedbackResult convertToEntityAttribute(String json) {
    return json == null ? null : JSON_MAPPER.readValue(json, PartFeedbackResult.class);
  }
}
