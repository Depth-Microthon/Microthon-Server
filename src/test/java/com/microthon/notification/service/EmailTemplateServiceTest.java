package com.microthon.notification.service;

import com.microthon.notification.dto.EmailContent;
import com.microthon.notification.enums.NotificationType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class EmailTemplateServiceTest {

  @Autowired
  private EmailTemplateService emailTemplateService;

  // 모든 알림 유형의 이메일 템플릿 생성 테스트
  @ParameterizedTest(name = "{0} 이메일 템플릿 생성 테스트")
  @EnumSource(NotificationType.class)
  void createsEmailTemplatesForAllNotificationTypes(
    NotificationType type
  ) {
    Map<String, Object> params;

    if (type == NotificationType.SIGNUP_CODE) {
      // 회원가입 인증 코드 전용 파라미터
      params = Map.of(
        "nickname", "테스트 사용자",
        "code", "123456",
        "expiresIn", "5분"
      );
    } else {
      // 일반 알림 공통 파라미터
      params = Map.of(
        "nickname", "테스트 사용자",
        "content", "Microthon 알림 테스트입니다.",
        "details", List.of(
          "테스트 핵심 정보 1",
          "테스트 핵심 정보 2"
        ),
        "link", "https://microthon.co.kr",
        "contestName", "테스트 대회"
      );
    }

    EmailContent result =
      emailTemplateService.create(type, params);

    // 이메일 생성 여부
    assertNotNull(result, type + " 이메일 생성 결과가 null입니다.");

    // 제목 검증
    assertNotNull(result.subject(), type + " 이메일 제목이 null입니다.");
    assertFalse(result.subject().isBlank(),
      type + " 이메일 제목이 비어 있습니다.");

    // HTML 본문 검증
    assertNotNull(result.html(), type + " HTML 본문이 null입니다.");
    assertFalse(result.html().isBlank(),
      type + " HTML 본문이 비어 있습니다.");

    assertTrue(result.html().contains("Microthon"),
      type + " HTML 본문에 서비스명이 없습니다.");

    if (type == NotificationType.SIGNUP_CODE) {
      // 회원가입 인증 코드 전용 템플릿 검증
      assertTrue(result.html().contains("123456"),
        "회원가입 인증 코드가 본문에 없습니다.");
    } else {
      // 알림 유형별 기본 문구 사용 여부 검증
      assertFalse(result.html().contains("Microthon 알림 테스트입니다."),
        type + " 기본 본문 대신 테스트용 content가 사용되었습니다.");

      // 핵심 정보 출력 여부
      assertTrue(result.html().contains("테스트 핵심 정보 1"),
        type + " 핵심 정보가 본문에 없습니다.");

      assertTrue(result.html().contains("테스트 핵심 정보 2"),
        type + " 핵심 정보가 본문에 없습니다.");

      // 링크 출력 여부
      assertTrue(result.html().contains("https://microthon.co.kr"),
        type + " 링크가 본문에 없습니다.");
    }
  }
}
