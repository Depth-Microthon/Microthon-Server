package com.microthon.auth.controller;

import com.microthon.auth.dto.PasswordResetCheckResponse;
import com.microthon.auth.dto.PasswordResetMailRequest;
import com.microthon.auth.dto.PasswordResetRequest;
import com.microthon.auth.service.PasswordResetService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth/password-reset")
@RequiredArgsConstructor
public class PasswordResetController {

  private final PasswordResetService passwordResetService;

  @Operation(summary = "비밀번호 재설정 메일 요청")
  @PostMapping
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void sendMail(@Valid @RequestBody PasswordResetMailRequest request) {
    passwordResetService.sendMail(request.email());
  }

  @Operation(summary = "재설정 링크 확인")
  @GetMapping("/{token}")
  public PasswordResetCheckResponse check(@PathVariable String token) {
    return passwordResetService.check(token);
  }

  @Operation(summary = "새 비밀번호 저장")
  @PostMapping("/{token}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void reset(@PathVariable String token, @Valid @RequestBody PasswordResetRequest request) {
    passwordResetService.reset(token, request.newPassword());
  }
}
