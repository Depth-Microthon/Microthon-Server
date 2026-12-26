package com.microthon.user.dto;

import java.time.LocalDateTime;

public record MarketingConsentResponse(boolean agreed, LocalDateTime changedAt) {}
