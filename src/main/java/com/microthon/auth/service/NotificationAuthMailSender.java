package com.microthon.auth.service;

import com.microthon.auth.error.AuthErrorCode;
import com.microthon.global.error.BusinessException;
import com.microthon.notification.enums.NotificationType;
import com.microthon.notification.provided.EmailSendException;
import com.microthon.notification.service.NotificationFacade;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile({"local", "dev"})
@RequiredArgsConstructor
public class NotificationAuthMailSender implements AuthMailSender {

  private final NotificationFacade notificationFacade;

  @Value("${microthon.frontend.base-url}")
  private String frontendBaseUrl;

  @Override
  public void sendSignupCode(String email, String code) {
    Map<String, Object> params =
        Map.of("eventKey", SecureTokens.hash(code), "code", code, "expiresIn", "5분");

    try {
      notificationFacade.sendToEmail(email, NotificationType.SIGNUP_CODE, params);
    } catch (EmailSendException e) {
      throw new BusinessException(AuthErrorCode.EMAIL_NOT_SEND);
    }
  }

  @Override
  public void sendPasswordReset(String email, String token) {
    String link =
        frontendBaseUrl.replaceAll("/+$", "")
            + "/reset-password?token="
            + URLEncoder.encode(token, StandardCharsets.UTF_8);

    Map<String, Object> params =
        Map.of(
            "eventKey",
            SecureTokens.hash(token),
            "nickname",
            "회원",
            "link",
            link,
            "details",
            List.of("비밀번호 재설정 링크 유효 시간: 30분", "본인이 요청하지 않았다면 이 메일을 무시해주세요."));

    notificationFacade.sendToEmail(email, NotificationType.PASSWORD_RESET, params);
  }
}
