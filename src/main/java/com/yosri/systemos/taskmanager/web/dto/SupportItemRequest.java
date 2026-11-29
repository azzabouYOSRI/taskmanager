package com.systemos.web.dto;

import com.systemos.domain.SupportKind;

public record SupportItemRequest(String title, String note, SupportKind kind, Boolean active) {}
