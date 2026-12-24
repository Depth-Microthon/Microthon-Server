package com.microthon.global.link;

import com.microthon.global.type.LinkType;
import com.microthon.global.type.ReadStatus;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** 링크 읽기의 가짜 구현 (local 전용) */
@Component
@Profile("local")
public class StubLinkContentReader implements LinkContentReader {

  @Override
  public boolean checkReachable(String url) {
    return true;
  }

  @Override
  public Boolean checkReadable(String url) {
    return LinkType.from(url) != LinkType.OTHER;
  }

  @Override
  public LinkContent read(String url) {
    if (LinkType.from(url) == LinkType.OTHER) {
      return LinkContent.notRead(ReadStatus.NOT_TARGET, false);
    }
    return LinkContent.ofText("개발용 예시 내용입니다. 실제 링크를 읽지 않았습니다.", false);
  }
}
