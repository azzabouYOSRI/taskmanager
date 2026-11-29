package com.systemos.web.dto;

import com.systemos.domain.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDate;
public record UpdateTaskRequest(@NotBlank @Pattern(regexp="(?i)^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$") String eventId,
                                String title, String notes, TaskState state, LocalDate weekOf, LocalDate todayDate,
                                Boolean important, LocalDate dueDate, Size size, Energy energy) {}
