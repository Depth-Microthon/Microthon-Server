package com.microthon.notification.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

// 실제 Resend API를 이용한 이메일 발송 테스트 클래스
@SpringBootTest
class ResendEmailSenderTest {

  @Autowired
  private EmailSender emailSender;

  // 이메일 발송 테스트
  @Test
  void sendsEmail() {

    String recipientEmail = "테스트에 사용할 본인의 실제 이메일을 여기에다가 작성@example.com";

    String subject = "[Microthon] 이메일 발송 테스트";

    String html = """
                <html>
                    <body>
                        <h2>Microthon 이메일 테스트</h2>
                        <p>이메일 발송이 정상적으로 이루어졌습니다.</p>
                    </body>
                </html>
                """;

    emailSender.send(
      recipientEmail,
      subject,
      html
    );
  }
}
