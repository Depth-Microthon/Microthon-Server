package com.microthon.auth.controller;

import com.microthon.auth.dto.EmailVerificationConfirmRequest;
import com.microthon.auth.dto.EmailVerificationConfirmResponse;
import com.microthon.auth.dto.EmailVerificationRequest;
import com.microthon.auth.dto.EmailVerificationResponse;
import com.microthon.auth.dto.LoginRequest;
import com.microthon.auth.dto.LoginResponse;
import com.microthon.auth.dto.MeResponse;
import com.microthon.auth.dto.SignupRequest;
import com.microthon.auth.dto.SignupResponse;
import com.microthon.auth.service.EmailVerificationService;
import com.microthon.auth.service.LoginResult;
import com.microthon.auth.service.LoginService;
import com.microthon.auth.service.LoginSessionService;
import com.microthon.auth.service.SignupService;
import com.microthon.global.security.LoginCookie;
import com.microthon.global.security.LoginUser;
import com.microthon.user.provided.UserReader;
import com.microthon.user.provided.UserSummary;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

  private final EmailVerificationService emailVerificationService;
  private final SignupService signupService;
  private final LoginCookie loginCookie;
  private final LoginService loginService;
  private final LoginSessionService loginSessionService;
  private final UserReader userReader;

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

  @Operation(summary = "가입하고 바로 로그인")
  @PostMapping("/signup")
  public ResponseEntity<SignupResponse> signup(
      @Valid @RequestBody SignupRequest request,
      @Parameter(hidden = true) @RequestHeader(value = HttpHeaders.USER_AGENT, required = false)
          String userAgent) {
    LoginResult result = signupService.signup(request, userAgent);
    return ResponseEntity.ok()
        .header(HttpHeaders.SET_COOKIE, loginCookie.create(result.token(), false).toString())
        .body(new SignupResponse(result.userId()));
  }

  @Operation(summary = "로그인")
  @PostMapping("/login")
  public ResponseEntity<LoginResponse> login(
      @Valid @RequestBody LoginRequest request,
      @Parameter(hidden = true) @RequestHeader(value = HttpHeaders.USER_AGENT, required = false)
          String userAgent) {
    LoginResult result = loginService.login(request, userAgent);
    UserSummary user = userReader.getUser(result.userId());
    return ResponseEntity.ok()
        .header(
            HttpHeaders.SET_COOKIE,
            loginCookie.create(result.token(), request.keepLoggedIn()).toString())
        .body(new LoginResponse(user.profileCompleted()));
  }

  @Operation(summary = "로그아웃 (요청한 기기만)")
  @PostMapping("/logout")
  public ResponseEntity<Void> logout(
      @Parameter(hidden = true) @CookieValue(LoginCookie.NAME) String token) {
    loginSessionService.logout(token);
    return ResponseEntity.noContent()
        .header(HttpHeaders.SET_COOKIE, loginCookie.expire().toString())
        .build();
  }

  @Operation(summary = "현재 로그인한 사용자")
  @GetMapping("/me")
  public MeResponse getMe(@Parameter(hidden = true) @AuthenticationPrincipal LoginUser loginUser) {
    UserSummary user = userReader.getUser(loginUser.userId());
    return new MeResponse(user.userId(), user.email(), user.nickname(), user.profileCompleted());
  }
}
