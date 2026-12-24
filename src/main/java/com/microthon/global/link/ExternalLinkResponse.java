package com.microthon.global.link;

/**
 * 외부 링크 응답
 *
 * @param url 리다이렉트 후 마지막 주소
 * @param contentType 없으면 null
 * @param truncated 앞부분만 받았는지
 */
record ExternalLinkResponse(
    int status, String url, String contentType, byte[] body, boolean truncated) {}
