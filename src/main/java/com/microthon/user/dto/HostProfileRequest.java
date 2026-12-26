package com.microthon.user.dto;

import com.microthon.global.validation.TextLength;
import com.microthon.user.entity.HostType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record HostProfileRequest(
    @NotNull(message = "주최자 유형을 선택해주세요") HostType hostType,
    @TextLength(max = 30, message = "단체 이름은 30자까지 입력할 수 있어요") String orgName,
    @NotBlank(message = "소개를 입력해주세요") @TextLength(max = 100, message = "소개는 100자까지 입력할 수 있어요")
        String intro,
    @Size(max = 500, message = "링크는 500자까지 입력할 수 있어요")
        @Pattern(regexp = "^$|https?://\\S+", message = "링크는 http:// 또는 https://로 시작해야 해요")
        String link) {}
