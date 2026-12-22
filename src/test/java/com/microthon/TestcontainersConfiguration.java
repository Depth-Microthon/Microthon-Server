package com.microthon;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.mysql.MySQLContainer;
import org.testcontainers.utility.DockerImageName;

/** 테스트용 MySQL. compose.yaml과 같은 이미지 버전을 씁니다. */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

  static final String MYSQL_IMAGE = "mysql:8.4";

  @Bean
  @ServiceConnection
  MySQLContainer mysqlContainer() {
    return new MySQLContainer(DockerImageName.parse(MYSQL_IMAGE));
  }
}
