package com.microthon.global.type;

import java.net.URI;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** 산출물 링크 종류. OTHER는 AI가 읽지 않음 */
public enum LinkType {
  GITHUB,
  GOOGLE_DOCS,
  GOOGLE_SHEETS,
  GOOGLE_SLIDES,
  FIGMA,
  OTHER;

  /** 주소로 링크 종류 판별 */
  public static LinkType from(String url) {
    URI uri = parse(url);
    if (uri == null || uri.getHost() == null || !isHttp(uri.getScheme())) {
      return OTHER;
    }
    List<String> segments = pathSegments(uri);
    String first = segments.isEmpty() ? "" : segments.getFirst();
    return switch (uri.getHost().toLowerCase(Locale.ROOT)) {
      // 저장소가 아닌 주소는 OTHER
      case "github.com", "www.github.com" -> segments.size() >= 2 ? GITHUB : OTHER;
      case "docs.google.com" -> fromGooglePath(first);
      case "figma.com", "www.figma.com" -> isFigmaFile(first, segments.size()) ? FIGMA : OTHER;
      default -> OTHER;
    };
  }

  private static LinkType fromGooglePath(String first) {
    return switch (first) {
      case "document" -> GOOGLE_DOCS;
      case "spreadsheets" -> GOOGLE_SHEETS;
      case "presentation" -> GOOGLE_SLIDES;
      default -> OTHER;
    };
  }

  private static boolean isFigmaFile(String first, int segmentCount) {
    return segmentCount >= 2 && List.of("design", "file", "proto").contains(first);
  }

  private static boolean isHttp(String scheme) {
    return "http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme);
  }

  private static List<String> pathSegments(URI uri) {
    if (uri.getPath() == null) {
      return List.of();
    }
    return Arrays.stream(uri.getPath().split("/")).filter(segment -> !segment.isEmpty()).toList();
  }

  private static URI parse(String url) {
    if (url == null) {
      return null;
    }
    try {
      return URI.create(url.strip());
    } catch (IllegalArgumentException e) {
      return null;
    }
  }
}
