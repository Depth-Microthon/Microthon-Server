package com.microthon.global.error;

/**
 * 항목별 검증 결과
 *
 * @param field 항목 경로. 요청 전체에 대한 검증이면 빈 문자열
 * @param reason 화면에 보여 줄 문장
 */
public record FieldMessage(String field, String reason) {}
