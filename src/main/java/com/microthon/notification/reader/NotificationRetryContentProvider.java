package com.microthon.notification.reader;

import com.microthon.notification.dto.RetryEmailContent;
import com.microthon.notification.entity.EmailLog;
import java.util.Optional;

/**
 * 실패한 이메일의 템플릿 데이터를 복구하는 인터페이스
 *
 * <p>이메일 본문을 EmailLog에 저장하지 않기 때문에 원본 업무 데이터에서 제목 및 본문에 필요한 파라미터를 다시 조회
 */
public interface NotificationRetryContentProvider {

  /**
   * 기존 발송 기록을 기준으로 재시도용 데이터를 복구
   *
   * <p>복구할 수 없는 경우 Optional.empty()를 반환
   */
  Optional<RetryEmailContent> rebuild(EmailLog emailLog);
}
