package com.microthon.auth.controller;

import com.microthon.auth.dto.EmailVerificationConfirmRequest;
import com.microthon.auth.dto.EmailVerificationConfirmResponse;
import com.microthon.auth.dto.EmailVerificationRequest;
import com.microthon.auth.dto.EmailVerificationResponse;
import com.microthon.auth.service.EmailVerificationService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

  private final EmailVerificationService emailVerificationService;

  @Operation(summary = "회원가입 인증 코드 발송")
  @PostMapping("/email-verifications")
  public EmailVerificationResponse sendVerificationCode(
      @Valid @RequestBody EmailVerificationRequest request) {
    return emailVerificationService.sendCode(request.email());
  }

  @Operation(summary = "회원가입 인증 코드 확인")
  @PostMapping("/email-verifications/confirm")
  public EmailVerificationConfirmResponse confirmVerificationCode(
      @Valid @RequestBody EmailVerificationConfirmRequest request) {
    return emailVerificationService.confirmCode(request.email(), request.code());
  }
}
