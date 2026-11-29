package com.systemos.web.dto;
import com.systemos.domain.Outcome;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
public record OutcomeRequest(@NotBlank String eventId, Long expectedRev, @NotNull Outcome outcome, Integer actualMinutes,
                             String detail, String followUpId, String followUpEventId, String followUpTitle,
                             String postponedEventId) {}
