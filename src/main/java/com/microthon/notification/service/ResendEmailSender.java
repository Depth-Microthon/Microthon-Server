package com.microthon.notification.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

// Resend API를 이용한 이메일 발송 구현체
@Component
public class ResendEmailSender implements EmailSender {

  private static final String RESEND_API_URL = "https://api.resend.com/emails";

  private final RestClient restClient;
  private final String apiKey;
  private final String fromEmail;

  public ResendEmailSender(
    @Value("${resend.api-key}") String apiKey,
    @Value("${resend.from-email}") String fromEmail
  ) {
    this.apiKey = apiKey;
    this.fromEmail = fromEmail;

    this.restClient = RestClient.builder()
      .baseUrl(RESEND_API_URL)
      .build();
  }

  // Resend API에 이메일 발송 요청을 보냄
  @Override
  public void send(
    String recipientEmail,
    String subject,
    String html
  ) {
    try {
      restClient.post()
        .contentType(MediaType.APPLICATION_JSON)
        .header("Authorization", "Bearer " + apiKey)
        .body(new ResendEmailRequest(
          fromEmail,
          List.of(recipientEmail),
          subject,
          html
        ))
        .retrieve()
        .toBodilessEntity();
    } catch (Exception e) {
      throw new EmailSendException (
        "Resend 이메일 발송에 실패했습니다", e
      );
    }
  }

  // Resend API 요청 DTO
  private record ResendEmailRequest (
    String from,
    List<String> to,
    String subject,
    String html
  ) {

  }
}
