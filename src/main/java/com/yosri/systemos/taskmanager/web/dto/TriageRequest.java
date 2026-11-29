package com.systemos.web.dto;
import com.systemos.domain.*;
import jakarta.validation.constraints.NotBlank;
public record TriageRequest(@NotBlank String eventId, Long expectedRev, String categoryId, Boolean important, Boolean urgent, Size size, Energy energy, String place) {}
