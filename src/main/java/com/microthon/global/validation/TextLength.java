package com.microthon.global.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** 글자 수 검증. 이모지도 1자로 셈. null은 통과 */
@Documented
@Constraint(validatedBy = TextLengthValidator.class)
@Target({
  ElementType.FIELD,
  ElementType.PARAMETER,
  ElementType.RECORD_COMPONENT,
  ElementType.TYPE_USE
})
@Retention(RetentionPolicy.RUNTIME)
public @interface TextLength {

  int min() default 0;

  int max();

  String message() default "{min}~{max}자로 입력해주세요";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
