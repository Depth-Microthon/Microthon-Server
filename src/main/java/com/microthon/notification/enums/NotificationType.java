package com.microthon.notification.enums;

public enum NotificationType {

  // 계정
  SIGNUP_CODE,          // 회원가입 이메일 인증 코드 발송
  PASSWORD_RESET,       // 비밀번호 재설정 인증 코드 발송
  PASSWORD_CHANGED,

  // 참가·팀
  INVITATION_RECEIVED,  // 다른 사용자가 보낸 팀 초대 수신
  INVITATION_RESPONDED, // 팀 초대에 대한 수락 또는 거절 결과 안내
  MEMBER_KICKED,        // 팀장이 팀원을 강제 퇴장시킴
  TEAM_DISBANDED,       // 팀 해체 및 소속 팀원 해산
  MATCHING_RESULT,      // 팀 또는 참가자 매칭 결과 안내
  MIN_SIZE_CANCELED,    // 최소 참가 인원 미달에 따른 팀 또는 참가 신청 취소 안내
  CONTEST_STARTED,      // 참가 중인 대회 시작 안내
  MEMBER_WITHDRAWN,     // 팀원의 중도 포기 또는 탈퇴 안내
  LEADER_SUCCEEDED,     // 팀장 권한 승계 안내
  TEAM_FORFEITED,       // 팀의 대회 참가 포기 처리 안내
  APPLY_RESTRICTED,     // 참가 신청 제한 안내

  // 제출·피드백
  SUBMIT_REMINDER,      // 결과물 제출 마감 전 알림
  MID_FEEDBACK_READY,   // 중간 피드백 결과 확인 가능 안내
  RESULT_ANNOUNCED,     // 대회 최종 심사 결과 발표 안내
  LATE_REPORT_READY,    // 지연 처리 관련 보고서 또는 결과 확인 안내

  // 주최자
  DRAFT_DELETE_WARNING, // 임시 저장된 대회 초안의 삭제 예정 안내
  JUDGING_STARTED,      // 대회 심사 시작 안내
  REPORT_REVIEW_READY,  // 주최자가 검토해야 할 보고서 접수 안내
  AWARD_CONFIRM_REQUEST,// 수상 결과 및 수상자 확정 요청 안내
  NO_AWARD_RESTRICTED,  // 수상 대상 없음에 따른 관련 처리 제한 안내
  REPORT_FAILED,        // 보고서 생성 또는 처리 실패 안내
  MATCHING_FAILED,      // 참가자 또는 팀 매칭 실패 안내
  MIN_TEAM_COUNT_NOT_MET, // 대회 시작 시 참가 팀이 최소 5팀에 미달함

  // 대회 변경
  CONTEST_CANCELED,     // 주최자에 의한 대회 취소 안내
  CONTEST_NOTICE,       // 대회 일정, 규정 등 주요 공지 및 변경 사항 안내

  // 채점·연동
  RUBRIC_DRAFT_READY,   // 채점 기준표 초안 생성 완료 안내
  SCORE_REVIEW_NEEDED,  // 채점 결과 검토 및 확인 요청
  ACCOUNT_LINK_EXPIRED  // 외부 서비스 계정 연동 만료 안내
}
