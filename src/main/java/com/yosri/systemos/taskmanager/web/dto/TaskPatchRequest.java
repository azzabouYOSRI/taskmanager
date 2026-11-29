package com.systemos.web.dto;
import com.systemos.domain.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
public record TaskPatchRequest(@NotBlank String eventId, Long expectedRev, String title, String notes, Boolean clearNotes,
                               String categoryId, Boolean clearCategory, Size size, Boolean clearSize,
                               Energy energy, Boolean clearEnergy, Boolean important, Boolean clearImportant, Boolean urgent, Boolean clearUrgent,
                               LocalDate dueDate, Boolean clearDueDate, Commitment commitment, Boolean clearCommitment,
                               String place, Boolean clearPlace) {}
