package com.systemos.web.dto;

public record SupportPlanRequest(String taskId, String cue, String tryResponse, String fallbackResponse, Boolean active) {}
