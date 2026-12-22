package com.microthon;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.testcontainers.junit.jupiter.Testcontainers;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Testcontainers(disabledWithoutDocker = true)
class MicrothonApplicationTests {

  @Test
  @DisplayName("애플리케이션이 MySQL에 연결해 시작된다")
  void contextLoads() {}
}
