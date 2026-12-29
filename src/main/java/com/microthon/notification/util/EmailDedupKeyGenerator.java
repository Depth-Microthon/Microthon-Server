package com.microthon.notification.util;

import com.microthon.notification.enums.NotificationType;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import org.springframework.stereotype.Component;

// 이메일 중복 방지 키 생성기
@Component
public class EmailDedupKeyGenerator {

  /**
   * 알림 종류, 수신자, 대회, 이벤트 시점 식별값을 조합
   *
   * <p>eventKey는 이벤트 발생 시점 또는 업무 이벤트 식별값
   */
  public String generate(
      NotificationType type,
      Long recipientUserId,
      String recipientEmail,
      Long contestId,
      String eventKey) {
    if (type == null || eventKey == null || eventKey.isBlank()) {
      throw new IllegalArgumentException("알림 종류와 이벤트 식별값은 필수입니다.");
    }

    String rawKey =
        String.join(
            ":",
            type.name(),
            recipientUserId == null ? "GUEST" : recipientUserId.toString(),
            recipientEmail == null ? "" : recipientEmail.trim().toLowerCase(),
            contestId == null ? "NO_CONTEST" : contestId.toString(),
            eventKey.trim());

    try {
      MessageDigest digest = MessageDigest.getInstance("SHA-256");
      byte[] hash = digest.digest(rawKey.getBytes(StandardCharsets.UTF_8));

      return HexFormat.of().formatHex(hash);
    } catch (NoSuchAlgorithmException exception) {
      throw new IllegalStateException("SHA-256 알고리즘을 사용할 수 없습니다", exception);
    }
  }
}
