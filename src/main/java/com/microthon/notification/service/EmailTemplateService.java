
package com.microthon.notification.service;

import com.microthon.notification.dto.EmailContent;
import com.microthon.notification.enums.NotificationType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class EmailTemplateService {

  private final String logoUrl;
  private final String supportEmail;
  private final Set<String> allowedLinkHosts;

  public EmailTemplateService(
    @Value("${microthon.email.logo-url}") String logoUrl,
    @Value("${microthon.email.support-email}") String supportEmail,
    @Value("${microthon.email.allowed-link-hosts}") List<String> allowedLinkHosts
  ) {
    if (allowedLinkHosts == null || allowedLinkHosts.isEmpty()) {
      throw new IllegalArgumentException(
        "이메일 링크 허용 도메인을 설정해야 합니다."
      );
    }

    this.allowedLinkHosts = allowedLinkHosts.stream()
      .filter(host -> host != null && !host.isBlank())
      .map(String::trim)
      .map(host -> host.toLowerCase(Locale.ROOT))
      .collect(Collectors.toUnmodifiableSet());

    if (this.allowedLinkHosts.isEmpty()) {
      throw new IllegalArgumentException(
        "유효한 이메일 링크 허용 도메인이 없습니다."
      );
    }

    this.logoUrl = validateHttpsUrl(logoUrl, "logo-url");
    this.supportEmail = validateEmail(supportEmail);
  }

  /**
   * 알림 유형에 맞는 이메일 템플릿을 생성합니다.
   *
   * SIGNUP_CODE는 인증 코드 전용 템플릿으로 분기합니다.
   *
   * 일반 알림 params:
   * - nickname: 수신자 닉네임
   * - details: 핵심 정보 (2~3줄)
   * - link: 이동할 서비스 URL
   * - contestName: 대회명 (선택)
   *
   * 본문과 버튼 문구는 NotificationType에 따라 자동으로 결정합니다.
   */
  public EmailContent create(
    NotificationType type,
    Map<String, Object> params
  ) {
    if (type == null) {
      throw new IllegalArgumentException("알림 유형은 필수입니다.");
    }

    if (params == null) {
      throw new IllegalArgumentException("이메일 파라미터는 필수입니다.");
    }

    if (type == NotificationType.SIGNUP_CODE) {
      return createSignupCodeEmail(params);
    }

    String nickname = getRequiredString(params, "nickname");

    String link = validateServiceLink(
      getRequiredString(params, "link")
    );

    List<String> details = getRequiredDetails(params);

    String contestName = getOptionalString(params, "contestName");

    // 알림 유형에 맞는 본문과 버튼 문구 자동 결정
    NotificationMessage message = getNotificationMessage(type);

    String title = getNotificationTitle(type);
    String subject = createSubject(title, contestName);

    StringBuilder html = new StringBuilder();

    appendDocumentStart(html);
    appendHeader(html);
    appendGreeting(html, nickname);
    appendContent(html, message.content());
    appendDetails(html, details);
    appendActionLink(html, link, message.actionText());
    appendFooter(html);
    appendDocumentEnd(html);

    return new EmailContent(subject, html.toString());
  }

  /**
   * 회원가입 인증 코드 이메일을 생성합니다.
   */
  private EmailContent createSignupCodeEmail(
    Map<String, Object> params
  ) {
    String code = getRequiredString(params, "code");
    String expiresIn = getRequiredString(params, "expiresIn");
    String nickname = getOptionalString(params, "nickname");

    String subject = createSubject(
      getNotificationTitle(NotificationType.SIGNUP_CODE),
      null
    );

    StringBuilder html = new StringBuilder();

    appendDocumentStart(html);
    appendHeader(html);

    if (nickname != null) {
      appendGreeting(html, nickname);
    } else {
      appendGreetingWithoutNickname(html);
    }

    html.append("""
                <p style="margin:0 0 20px;
                          color:#333333;
                          font-size:15px;
                          line-height:1.7;">
                    Microthon 회원가입을 위한 인증 코드입니다.
                    아래 인증 코드를 입력해 주세요.
                </p>
                """);

    html.append("""
                <div style="margin:24px 0;
                            padding:24px;
                            background-color:#f5f6f8;
                            border-radius:8px;
                            text-align:center;">
                    <span style="font-size:28px;
                                 font-weight:bold;
                                 letter-spacing:6px;
                                 color:#222222;">
                """);

    html.append(escapeHtml(code));

    html.append("""
                    </span>
                </div>
                """);

    html.append("""
                <p style="margin:0 0 24px;
                          color:#888888;
                          font-size:13px;
                          text-align:center;">
                    인증 코드 유효 시간:
                """);

    html.append(escapeHtml(expiresIn));

    html.append("""
                </p>
                """);

    appendFooter(html);
    appendDocumentEnd(html);

    return new EmailContent(subject, html.toString());
  }

  /**
   * NotificationType별 본문과 버튼 문구를 반환합니다.
   *
   * 본문 설명은 1~2문장으로 구성합니다.
   */
  private NotificationMessage getNotificationMessage(
    NotificationType type
  ) {
    return switch (type) {

      // 계정
      case SIGNUP_CODE ->
        new NotificationMessage(
          "Microthon 회원가입을 위한 인증 코드입니다.",
          "인증 코드 확인하기"
        );

      case PASSWORD_RESET ->
        new NotificationMessage(
          "비밀번호 재설정 요청이 접수되었습니다. "
            + "아래 버튼을 눌러 비밀번호를 재설정해 주세요.",
          "비밀번호 재설정하기"
        );

      case PASSWORD_CHANGED ->
        new NotificationMessage(
          "Microthon 계정의 비밀번호가 변경되었습니다. "
            + "본인이 변경한 것이 아니라면 계정 보안을 확인해 주세요.",
          "계정 확인하기"
        );

      // 참가·팀
      case INVITATION_RECEIVED ->
        new NotificationMessage(
          "팀장으로부터 대회 참가를 위한 팀 초대를 받았습니다. "
            + "아래 버튼에서 초대 내용을 확인해 주세요.",
          "초대 확인하기"
        );

      case INVITATION_RESPONDED ->
        new NotificationMessage(
          "팀 초대에 대한 응답이 도착했습니다. "
            + "초대 수락 또는 거절 결과를 확인해 주세요.",
          "팀 확인하기"
        );

      case MEMBER_KICKED ->
        new NotificationMessage(
          "참여 중이던 팀에서 제외되었습니다. "
            + "아래 버튼에서 팀 관련 정보를 확인해 주세요.",
          "대회 보기"
        );

      case TEAM_DISBANDED ->
        new NotificationMessage(
          "참여 중이던 팀이 해체되었습니다. "
            + "아래 버튼에서 관련 정보를 확인해 주세요.",
          "팀 확인하기"
        );

      case MATCHING_RESULT ->
        new NotificationMessage(
          "대회 팀 매칭 결과가 도착했습니다. "
            + "매칭된 팀원과 팀 정보를 확인해 주세요.",
          "팀 확인하기"
        );

      case MIN_SIZE_CANCELED ->
        new NotificationMessage(
          "팀 인원이 최소 인원에 도달하지 않아 신청이 취소되었습니다. "
            + "다른 대회를 확인해 주세요.",
          "다른 대회 둘러보기"
        );

      case CONTEST_STARTED ->
        new NotificationMessage(
          "참가 중인 대회가 시작되었습니다. "
            + "대회 일정과 진행 정보를 확인해 주세요.",
          "대회 확인하기"
        );

      case MEMBER_WITHDRAWN ->
        new NotificationMessage(
          "팀원이 팀에서 탈퇴했습니다. "
            + "현재 팀 구성과 진행 상황을 확인해 주세요.",
          "팀 확인하기"
        );

      case LEADER_SUCCEEDED ->
        new NotificationMessage(
          "팀장 선정이 완료되었습니다. "
            + "팀장으로서 필요한 사항을 확인해 주세요.",
          "팀 확인하기"
        );

      case TEAM_FORFEITED ->
        new NotificationMessage(
          "팀원이 팀 포기 의사를 표시했습니다. "
            + "팀의 현재 상태를 확인해 주세요.",
          "팀 확인하기"
        );

      case APPLY_RESTRICTED ->
        new NotificationMessage(
          "현재 조건으로는 대회 신청이 제한됩니다. "
            + "제한 사유와 관련 안내를 확인해 주세요.",
          "안내 확인하기"
        );

      // 제출·피드백
      case SUBMIT_REMINDER ->
        new NotificationMessage(
          "최종 제출 마감이 다가오고 있습니다. "
            + "마감 시간 전에 결과물을 제출해 주세요.",
          "제출하러 가기"
        );

      case MID_FEEDBACK_READY ->
        new NotificationMessage(
          "중간 피드백이 도착했습니다. "
            + "팀에 전달된 피드백 내용을 확인해 주세요.",
          "피드백 보기"
        );

      case RESULT_ANNOUNCED ->
        new NotificationMessage(
          "대회 결과가 발표되었습니다. "
            + "최종 결과와 수상 여부를 확인해 주세요.",
          "결과 확인하기"
        );

      case LATE_REPORT_READY ->
        new NotificationMessage(
          "최종 리포트가 생성되었습니다. "
            + "아래 버튼에서 리포트 내용을 확인해 주세요.",
          "리포트 보기"
        );

      // 주최자
      case DRAFT_DELETE_WARNING ->
        new NotificationMessage(
          "작성 중인 대회 초안이 삭제될 예정입니다. "
            + "삭제 예정일 전에 초안 상태를 확인해 주세요.",
          "대회 초안 확인하기"
        );

      case JUDGING_STARTED ->
        new NotificationMessage(
          "대회 심사를 시작할 수 있습니다. "
            + "심사 대상과 관련 정보를 확인해 주세요.",
          "심사 시작하기"
        );

      case REPORT_REVIEW_READY ->
        new NotificationMessage(
          "참가 팀의 리포트가 모두 생성되었습니다. "
            + "리포트를 검토해 주세요.",
          "리포트 검토하기"
        );

      case AWARD_CONFIRM_REQUEST ->
        new NotificationMessage(
          "수상 확정이 필요한 대회 결과가 있습니다. "
            + "수상 대상을 확인하고 확정해 주세요.",
          "수상 확정하기"
        );

      case NO_AWARD_RESTRICTED ->
        new NotificationMessage(
          "대회 진행 조건을 충족하지 못해 수상 처리가 제한됩니다. "
            + "관련 안내를 확인해 주세요.",
          "결과 확인하기"
        );

      case REPORT_FAILED ->
        new NotificationMessage(
          "대회 리포트 생성에 실패했습니다. "
            + "생성 상태와 오류 관련 정보를 확인해 주세요.",
          "리포트 확인하기"
        );

      case MATCHING_FAILED ->
        new NotificationMessage(
          "대회 팀 매칭에 문제가 발생했습니다. "
            + "대회 관리 화면에서 진행 상태를 확인해 주세요.",
          "대회 관리하기"
        );

      case MIN_TEAM_COUNT_NOT_MET ->
        new NotificationMessage(
          "대회 시작 조건인 최소 팀 수를 충족하지 못했습니다. "
            + "대회 진행 상태를 확인해 주세요.",
          "대회 관리하기"
        );

      // 대회 변경
      case CONTEST_CANCELED ->
        new NotificationMessage(
          "신청한 대회가 취소되었습니다. "
            + "다른 대회 정보를 확인해 주세요.",
          "다른 대회 둘러보기"
        );

      case CONTEST_NOTICE ->
        new NotificationMessage(
          "참가 중인 대회에 새로운 공지가 등록되었습니다. "
            + "공지 내용을 확인해 주세요.",
          "공지 확인하기"
        );

      // 채점·연동
      case RUBRIC_DRAFT_READY ->
        new NotificationMessage(
          "평가 기준 초안이 준비되었습니다. "
            + "평가 기준 내용을 확인해 주세요.",
          "평가 기준 확인하기"
        );

      case SCORE_REVIEW_NEEDED ->
        new NotificationMessage(
          "검토가 필요한 평가 점수가 있습니다. "
            + "점수와 평가 내용을 확인해 주세요.",
          "점수 검토하기"
        );

      case ACCOUNT_LINK_EXPIRED ->
        new NotificationMessage(
          "계정 연동이 만료되었습니다. "
            + "서비스 이용을 위해 계정 연동 상태를 확인해 주세요.",
          "계정 연동하기"
        );
    };
  }

  /**
   * 알림 유형별 기본 이메일 제목을 반환합니다.
   */
  private String getNotificationTitle(NotificationType type) {
    return switch (type) {

      // 계정
      case SIGNUP_CODE -> "회원가입 인증 코드";
      case PASSWORD_RESET -> "비밀번호 재설정 안내";
      case PASSWORD_CHANGED -> "비밀번호 변경 완료";

      // 참가·팀
      case INVITATION_RECEIVED -> "팀 초대 안내";
      case INVITATION_RESPONDED -> "팀 초대 응답 안내";
      case MEMBER_KICKED -> "팀원 제외 안내";
      case TEAM_DISBANDED -> "팀 해체 안내";
      case MATCHING_RESULT -> "팀 매칭 결과 안내";
      case MIN_SIZE_CANCELED -> "최소 인원 미달 안내";
      case CONTEST_STARTED -> "대회 시작 안내";
      case MEMBER_WITHDRAWN -> "팀원 탈퇴 안내";
      case LEADER_SUCCEEDED -> "팀장 선정 안내";
      case TEAM_FORFEITED -> "팀 포기 안내";
      case APPLY_RESTRICTED -> "신청 제한 안내";

      // 제출·피드백
      case SUBMIT_REMINDER -> "제출 마감 리마인드";
      case MID_FEEDBACK_READY -> "중간 피드백 안내";
      case RESULT_ANNOUNCED -> "결과 발표 안내";
      case LATE_REPORT_READY -> "최종 리포트 안내";

      // 주최자
      case DRAFT_DELETE_WARNING -> "대회 초안 삭제 예정 안내";
      case JUDGING_STARTED -> "심사 시작 안내";
      case REPORT_REVIEW_READY -> "리포트 검토 안내";
      case AWARD_CONFIRM_REQUEST -> "수상 확정 요청";
      case NO_AWARD_RESTRICTED -> "수상 제한 안내";
      case REPORT_FAILED -> "리포트 생성 실패 안내";
      case MATCHING_FAILED -> "팀 매칭 실패 안내";
      case MIN_TEAM_COUNT_NOT_MET -> "최소 5팀 미달 안내";

      // 대회 변경
      case CONTEST_CANCELED -> "대회 취소 안내";
      case CONTEST_NOTICE -> "대회 공지 안내";

      // 채점·연동
      case RUBRIC_DRAFT_READY -> "평가 기준 초안 안내";
      case SCORE_REVIEW_NEEDED -> "점수 검토 요청";
      case ACCOUNT_LINK_EXPIRED -> "계정 연동 만료 안내";
    };
  }

  /**
   * 이메일 HTML 문서 시작 부분입니다.
   */
  private void appendDocumentStart(StringBuilder html) {
    html.append("""
                <!DOCTYPE html>
                <html lang="ko">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport"
                          content="width=device-width, initial-scale=1.0">
                    <title>Microthon</title>
                </head>
                <body style="margin:0;
                             padding:0;
                             background-color:#f5f6f8;
                             font-family:Arial, sans-serif;">
                    <div style="max-width:600px;
                                margin:0 auto;
                                padding:32px 20px;">
                        <div style="background-color:#ffffff;
                                    padding:32px;
                                    border-radius:12px;">
                """);
  }

  /**
   * 공통 로고를 출력합니다.
   */
  private void appendHeader(StringBuilder html) {
    html.append("<div style=\"margin-bottom:32px;text-align:center;\">")
      .append("<img src=\"")
      .append(escapeHtml(logoUrl))
      .append("\" alt=\"Microthon\" ")
      .append("style=\"max-width:160px;height:auto;\">")
      .append("</div>");
  }

  /**
   * 닉네임이 포함된 인사말을 출력합니다.
   */
  private void appendGreeting(
    StringBuilder html,
    String nickname
  ) {
    html.append("""
                <p style="margin:0 0 24px;
                          color:#222222;
                          font-size:16px;
                          font-weight:bold;">
                """);

    html.append(escapeHtml(nickname));
    html.append("님, 안녕하세요.</p>");
  }

  /**
   * 닉네임이 없는 경우 사용하는 인사말입니다.
   */
  private void appendGreetingWithoutNickname(StringBuilder html) {
    html.append("""
                <p style="margin:0 0 24px;
                          color:#222222;
                          font-size:16px;
                          font-weight:bold;">
                    안녕하세요.
                </p>
                """);
  }

  /**
   * 알림 유형별 본문을 출력합니다.
   * 본문 설명은 1~2문장으로 구성합니다.
   */
  private void appendContent(
    StringBuilder html,
    String content
  ) {
    html.append("""
                <p style="margin:0 0 24px;
                          color:#333333;
                          font-size:15px;
                          line-height:1.7;">
                """);

    html.append(escapeHtml(content));
    html.append("</p>");
  }

  /**
   * 핵심 정보를 출력합니다.
   * 2~3개 항목으로 구성합니다.
   */
  private void appendDetails(
    StringBuilder html,
    List<String> details
  ) {
    html.append("""
                <div style="margin:24px 0;
                            padding:20px;
                            background-color:#f5f6f8;
                            border-radius:8px;">
                """);

    for (String detail : details) {
      html.append("""
                    <p style="margin:0 0 8px;
                              color:#333333;
                              font-size:14px;
                              line-height:1.6;">
                    """);

      html.append(escapeHtml(detail));
      html.append("</p>");
    }

    html.append("</div>");
  }

  /**
   * 이동 버튼과 버튼 아래 일반 URL을 출력합니다.
   * 두 링크는 동일한 URL을 사용합니다.
   */
  private void appendActionLink(
    StringBuilder html,
    String link,
    String actionText
  ) {
    String escapedLink = escapeHtml(link);
    String escapedActionText = escapeHtml(actionText);

    html.append("""
                <div style="margin:32px 0;text-align:center;">
                """);

    html.append("<a href=\"")
      .append(escapedLink)
      .append("\" style=\"display:inline-block;")
      .append("padding:14px 28px;")
      .append("background-color:#333333;")
      .append("color:#ffffff;")
      .append("text-decoration:none;")
      .append("border-radius:6px;")
      .append("font-size:14px;")
      .append("font-weight:bold;\">")
      .append(escapedActionText)
      .append("</a>");

    html.append("</div>");

    html.append("""
                <p style="margin:0 0 24px;
                          color:#777777;
                          font-size:12px;
                          line-height:1.6;
                          word-break:break-all;">
                    버튼이 작동하지 않는 경우
                    아래 주소를 복사해 접속해 주세요.<br>
                """);

    html.append("<a href=\"")
      .append(escapedLink)
      .append("\" style=\"color:#555555;\">")
      .append(escapedLink)
      .append("</a>");

    html.append("</p>");
  }

  /**
   * 공통 푸터를 출력합니다.
   */
  private void appendFooter(StringBuilder html) {
    html.append("""
                <div style="margin-top:36px;
                            padding-top:20px;
                            border-top:1px solid #eeeeee;
                            color:#888888;
                            font-size:12px;
                            line-height:1.8;">

                    <p style="margin:0 0 8px;">
                        본 메일은 서비스 이용에 필요한 필수 안내 메일입니다.
                        필수 안내 메일은 수신 동의 여부와 관계없이 발송됩니다.
                    </p>
                """);

    html.append("<p style=\"margin:0 0 8px;\">문의: ")
      .append("<a href=\"mailto:")
      .append(escapeHtml(supportEmail))
      .append("\" style=\"color:#666666;\">")
      .append(escapeHtml(supportEmail))
      .append("</a>")
      .append("</p>");

    html.append("""
                    <p style="margin:16px 0 0;">
                        보낸 사람: Microthon
                    </p>
                </div>
                """);
  }

  /**
   * 이메일 HTML 문서 종료 부분입니다.
   */
  private void appendDocumentEnd(StringBuilder html) {
    html.append("""
                        </div>
                    </div>
                </body>
                </html>
                """);
  }

  /**
   * 이메일 제목 형식:
   * [Microthon] 알림 제목 · 대회명
   */
  private String createSubject(
    String title,
    String contestName
  ) {
    StringBuilder subject = new StringBuilder("[Microthon] ");

    subject.append(sanitizeSubjectValue(title));

    if (contestName != null && !contestName.isBlank()) {
      subject.append(" · ")
        .append(sanitizeSubjectValue(contestName));
    }

    return subject.toString();
  }

  /**
   * 핵심 정보가 2~3개인지 검증합니다.
   * 각 항목은 한 줄이어야 합니다.
   */
  private List<String> getRequiredDetails(
    Map<String, Object> params
  ) {
    Object value = params.get("details");

    if (!(value instanceof List<?> list)) {
      throw new IllegalArgumentException(
        "details는 문자열 목록이어야 합니다."
      );
    }

    if (list.size() < 2 || list.size() > 3) {
      throw new IllegalArgumentException(
        "핵심 정보는 2~3줄이어야 합니다."
      );
    }

    return list.stream()
      .map(item -> {
        if (!(item instanceof String detail)
          || detail.isBlank()) {
          throw new IllegalArgumentException(
            "핵심 정보는 비어 있지 않은 문자열이어야 합니다."
          );
        }

        if (detail.contains("\n")
          || detail.contains("\r")) {
          throw new IllegalArgumentException(
            "핵심 정보는 한 줄씩 입력해야 합니다."
          );
        }

        return detail.trim();
      })
      .toList();
  }

  /**
   * 필수 문자열 파라미터를 가져옵니다.
   */
  private String getRequiredString(
    Map<String, Object> params,
    String key
  ) {
    String value = getOptionalString(params, key);

    if (value == null) {
      throw new IllegalArgumentException(
        key + " 값은 필수입니다."
      );
    }

    return value;
  }

  /**
   * 선택 문자열 파라미터를 가져옵니다.
   */
  private String getOptionalString(
    Map<String, Object> params,
    String key
  ) {
    Object value = params.get(key);

    if (value == null) {
      return null;
    }

    if (!(value instanceof String stringValue)
      || stringValue.isBlank()) {
      throw new IllegalArgumentException(
        key + " 값은 비어 있지 않은 문자열이어야 합니다."
      );
    }

    return stringValue.trim();
  }

  /**
   * 서비스 내부에서 사용하는 링크인지 검증합니다.
   * HTTPS 및 허용된 호스트만 허용합니다.
   */
  private String validateServiceLink(String url) {
    String validatedUrl = validateHttpsUrl(url, "link");

    URI uri = URI.create(validatedUrl);
    String host = uri.getHost().toLowerCase(Locale.ROOT);

    boolean allowed = allowedLinkHosts.stream()
      .anyMatch(allowedHost ->
        host.equals(allowedHost)
          || host.endsWith("." + allowedHost)
      );

    if (!allowed) {
      throw new IllegalArgumentException(
        "허용되지 않은 서비스 링크입니다."
      );
    }

    return validatedUrl;
  }

  /**
   * HTTPS URL인지 검증합니다.
   */
  private String validateHttpsUrl(
    String url,
    String fieldName
  ) {
    try {
      URI uri = URI.create(url);

      if (!"https".equalsIgnoreCase(uri.getScheme())
        || uri.getHost() == null
        || uri.getUserInfo() != null
        || uri.getFragment() != null) {
        throw new IllegalArgumentException();
      }

      return uri.toASCIIString();

    } catch (RuntimeException exception) {
      throw new IllegalArgumentException(
        fieldName + "은 올바른 HTTPS URL이어야 합니다.",
        exception
      );
    }
  }

  /**
   * 문의 이메일 주소를 검증합니다.
   */
  private String validateEmail(String email) {
    if (email == null
      || !email.matches(
      "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    )) {
      throw new IllegalArgumentException(
        "올바른 문의 이메일 주소가 아닙니다."
      );
    }

    return email;
  }

  /**
   * 이메일 제목에 CRLF가 삽입되는 것을 방지합니다.
   */
  private String sanitizeSubjectValue(String value) {
    if (value == null
      || value.isBlank()
      || value.contains("\r")
      || value.contains("\n")) {
      throw new IllegalArgumentException(
        "이메일 제목은 비어 있을 수 없으며 줄바꿈을 포함할 수 없습니다."
      );
    }

    return value.trim();
  }

  /**
   * HTML 특수문자를 이스케이프합니다.
   */
  private String escapeHtml(String value) {
    if (value == null) {
      return "";
    }

    return value
      .replace("&", "&amp;")
      .replace("<", "&lt;")
      .replace(">", "&gt;")
      .replace("\"", "&quot;")
      .replace("'", "&#39;");
  }

  /**
   * 알림 유형별 이메일 본문과 버튼 문구
   */
  private record NotificationMessage(
    String content,
    String actionText
  ) {
  }
}
