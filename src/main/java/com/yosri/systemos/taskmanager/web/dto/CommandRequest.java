package com.systemos.web.dto;
import jakarta.validation.constraints.NotBlank;
public record CommandRequest(@NotBlank String eventId, Long expectedRev, String detail) {}
