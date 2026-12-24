package com.microthon.global.link;

import com.microthon.global.type.ReadStatus;
import java.util.List;

/**
 * 링크에서 읽은 내용. 저장하거나 로그에 남기지 않음
 *
 * @param images 화면 이미지 (Figma)
 * @param truncated 일부만 읽었는지
 * @param retryable 다시 읽으면 될 수 있는지
 */
public record LinkContent(
    ReadStatus readStatus, String text, List<Image> images, boolean truncated, boolean retryable) {

  public static LinkContent ofText(String text, boolean truncated) {
    return new LinkContent(ReadStatus.READ, text, List.of(), truncated, false);
  }

  public static LinkContent ofImages(List<Image> images, boolean truncated) {
    return new LinkContent(ReadStatus.READ, "", List.copyOf(images), truncated, false);
  }

  public static LinkContent notRead(ReadStatus readStatus, boolean retryable) {
    return new LinkContent(readStatus, "", List.of(), false, retryable);
  }

  /** 읽은 분량. 이미지는 장 수, 글은 글자 수 */
  public int readLength() {
    return images.isEmpty() ? text.codePointCount(0, text.length()) : images.size();
  }

  /**
   * @param name 화면 이름
   * @param mediaType 예: {@code image/png}
   */
  public record Image(String name, String mediaType, byte[] data) {}
}
