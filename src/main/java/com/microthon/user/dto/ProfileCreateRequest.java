package com.microthon.user.dto;

import com.microthon.global.type.Part;
import com.microthon.global.validation.TextLength;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/** 첫 프로필 저장 요청. interestPart와 bio는 선택 */
public record ProfileCreateRequest(
    @NotNull(message = "닉네임을 입력해주세요")
        @Pattern(regexp = NicknameRule.REGEXP, message = NicknameRule.MESSAGE)
        String nickname,
    @NotNull(message = "경험 수준을 선택해주세요")
        @Min(value = 1, message = "경험 수준은 1~3 중에서 선택해주세요")
        @Max(value = 3, message = "경험 수준은 1~3 중에서 선택해주세요")
        Integer experienceLevel,
    Part interestPart,
    @TextLength(max = 50, message = "한 줄 소개는 50자까지 입력할 수 있어요") String bio) {}
