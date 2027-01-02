package com.microthon.feedback.result;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import tools.jackson.databind.json.JsonMapper;

/** 최종 리포트를 JSON 컬럼에 저장 */
@Converter
public class FinalReportResultConverter implements AttributeConverter<FinalReportResult, String> {

  private static final JsonMapper JSON_MAPPER = JsonMapper.builder().build();

  @Override
  public String convertToDatabaseColumn(FinalReportResult result) {
    return result == null ? null : JSON_MAPPER.writeValueAsString(result);
  }

  @Override
  public FinalReportResult convertToEntityAttribute(String json) {
    return json == null ? null : JSON_MAPPER.readValue(json, FinalReportResult.class);
  }
}
