package com.systemos.web.dto;
import jakarta.validation.constraints.NotBlank;
public record CreateTaskRequest(@NotBlank String eventId,@NotBlank String title,String notes){}
