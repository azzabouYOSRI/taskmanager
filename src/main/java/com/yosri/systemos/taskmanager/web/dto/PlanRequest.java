package com.systemos.web.dto;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
public record PlanRequest(@NotBlank String eventId, Long expectedRev, LocalDate weekOf, LocalDate todayDate, boolean override) {}
