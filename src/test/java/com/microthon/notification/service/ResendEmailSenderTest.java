package com.microthon.notification.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ResendEmailSenderTest {

  @Autowired
  private EmailSender emailSender;

  @Test
  void 이메일_발송_테스트() {

    String recipientEmail = "testersang12@gmail.com";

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
