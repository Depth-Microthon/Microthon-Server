package com.microthon.user.dto;

import jakarta.validation.constraints.NotNull;

public record MarketingConsentRequest(@NotNull(message = "동의 여부를 선택해주세요") Boolean agreed) {}
