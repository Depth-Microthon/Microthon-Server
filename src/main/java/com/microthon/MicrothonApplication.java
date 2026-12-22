package com.microthon;

import java.util.TimeZone;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MicrothonApplication {

  public static void main(String[] args) {
    // 서버 시간대는 한국 시간으로 고정 (협업 규약 8장)
    TimeZone.setDefault(TimeZone.getTimeZone("Asia/Seoul"));
    SpringApplication.run(MicrothonApplication.class, args);
  }
}
