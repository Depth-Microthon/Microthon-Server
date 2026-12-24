package com.microthon.global.error;

import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.validation.method.ParameterErrors;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import tools.jackson.core.JacksonException;

/** 예외를 오류 응답으로 변환 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

  private static final String REQUIRED = "필수 항목이에요";
  private static final String INVALID_VALUE = "올바른 값을 입력해주세요";

  @ExceptionHandler(BusinessException.class)
  public ResponseEntity<Object> handleBusiness(BusinessException exception) {
    return ResponseEntity.status(exception.getErrorCode().getStatus())
        .body(ErrorResponse.from(exception));
  }

  /** 동시에 수정해 version이 어긋난 경우 */
  @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
  public ResponseEntity<Object> handleVersionConflict() {
    return toResponse(CommonErrorCode.VERSION_CONFLICT, List.of());
  }

  @ExceptionHandler(AuthenticationException.class)
  public ResponseEntity<Object> handleUnauthenticated() {
    return toResponse(CommonErrorCode.UNAUTHENTICATED, List.of());
  }

  @ExceptionHandler(AccessDeniedException.class)
  public ResponseEntity<Object> handleForbidden() {
    return toResponse(CommonErrorCode.FORBIDDEN, List.of());
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<Object> handleUnexpected(Exception exception) {
    log.error("처리하지 못한 예외", exception);
    return toResponse(CommonErrorCode.INTERNAL_ERROR, List.of());
  }

  /** 본문, 묶음 파라미터 검증 실패 */
  @Override
  protected ResponseEntity<Object> handleMethodArgumentNotValid(
      MethodArgumentNotValidException exception,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    List<FieldMessage> fieldErrors =
        exception.getBindingResult().getAllErrors().stream()
            .map(GlobalExceptionHandler::toFieldMessage)
            .toList();
    return toResponse(CommonErrorCode.INVALID_INPUT, fieldErrors);
  }

  /** 개별 파라미터 검증 실패 */
  @Override
  protected ResponseEntity<Object> handleHandlerMethodValidationException(
      HandlerMethodValidationException exception,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    if (exception.isForReturnValue()) {
      return handleUnexpected(exception);
    }
    List<FieldMessage> fieldErrors = new ArrayList<>();
    exception
        .getParameterValidationResults()
        .forEach(result -> {
          if (result instanceof ParameterErrors errors) {
            errors.getAllErrors().forEach(error -> fieldErrors.add(toFieldMessage(error)));
            return;
          }
          String name = result.getMethodParameter().getParameterName();
          result
              .getResolvableErrors()
              .forEach(error -> fieldErrors.add(new FieldMessage(name, error.getDefaultMessage())));
        });
    return toResponse(CommonErrorCode.INVALID_INPUT, fieldErrors);
  }

  /** JSON 형식 오류, 없는 Enum 값 */
  @Override
  protected ResponseEntity<Object> handleHttpMessageNotReadable(
      HttpMessageNotReadableException exception,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    String field = exception.getCause() instanceof JacksonException cause ? toFieldPath(cause) : "";
    return toResponse(
        CommonErrorCode.INVALID_INPUT,
        field.isEmpty() ? List.of() : List.of(new FieldMessage(field, INVALID_VALUE)));
  }

  @Override
  protected ResponseEntity<Object> handleTypeMismatch(
      TypeMismatchException exception,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    String field =
        exception instanceof MethodArgumentTypeMismatchException mismatch
            ? mismatch.getName()
            : exception.getPropertyName();
    return toResponse(
        CommonErrorCode.INVALID_INPUT,
        field == null ? List.of() : List.of(new FieldMessage(field, INVALID_VALUE)));
  }

  @Override
  protected ResponseEntity<Object> handleMissingServletRequestParameter(
      MissingServletRequestParameterException exception,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    return toResponse(
        CommonErrorCode.INVALID_INPUT,
        List.of(new FieldMessage(exception.getParameterName(), REQUIRED)));
  }

  /** 그 밖의 스프링 MVC 예외 */
  @Override
  protected ResponseEntity<Object> handleExceptionInternal(
      Exception exception,
      Object body,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    CommonErrorCode errorCode = CommonErrorCode.fromStatus(status.value());
    if (errorCode == CommonErrorCode.INTERNAL_ERROR) {
      log.error("처리하지 못한 예외", exception);
    }
    return toResponse(errorCode, List.of());
  }

  private static ResponseEntity<Object> toResponse(
      ErrorCode errorCode, List<FieldMessage> fieldErrors) {
    return ResponseEntity.status(errorCode.getStatus())
        .body(ErrorResponse.of(errorCode, fieldErrors));
  }

  private static FieldMessage toFieldMessage(ObjectError objectError) {
    // 클래스에 붙인 제약은 항목 이름이 없음
    if (!(objectError instanceof FieldError error)) {
      return new FieldMessage("", objectError.getDefaultMessage());
    }
    // 변환 실패의 기본 문구에는 클래스 이름이 드러나므로 바꿈
    return new FieldMessage(
        error.getField(), error.isBindingFailure() ? INVALID_VALUE : error.getDefaultMessage());
  }

  /** 예: {@code criteria[0].maxScore} */
  private static String toFieldPath(JacksonException exception) {
    StringBuilder path = new StringBuilder();
    for (JacksonException.Reference reference : exception.getPath()) {
      if (reference.getPropertyName() == null) {
        path.append('[').append(reference.getIndex()).append(']');
        continue;
      }
      if (!path.isEmpty()) {
        path.append('.');
      }
      path.append(reference.getPropertyName());
    }
    return path.toString();
  }
}
