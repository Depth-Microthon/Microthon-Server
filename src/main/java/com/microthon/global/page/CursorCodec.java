package com.microthon.global.page;

import com.microthon.global.error.BusinessException;
import com.microthon.global.error.CommonErrorCode;
import java.util.Base64;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

/** 커서와 문자열 변환. 사용자가 고칠 수 있으므로 필수 값은 {@code long}처럼 null이 안 되는 타입으로 선언 */
public final class CursorCodec {

  private static final JsonMapper JSON_MAPPER =
      JsonMapper.builder()
          .enable(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES)
          .enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
          .build();

  private CursorCodec() {}

  public static String encode(Object cursor) {
    return Base64.getUrlEncoder()
        .withoutPadding()
        .encodeToString(JSON_MAPPER.writeValueAsBytes(cursor));
  }

  /** 잘못된 커서는 COMMON-400 */
  public static <T> T decode(String cursor, Class<T> type) {
    try {
      T decoded = JSON_MAPPER.readValue(Base64.getUrlDecoder().decode(cursor), type);
      if (decoded != null) {
        return decoded;
      }
    } catch (IllegalArgumentException | JacksonException e) {
      // 아래에서 같은 오류로 응답
    }
    throw new BusinessException(CommonErrorCode.INVALID_INPUT);
  }
}
