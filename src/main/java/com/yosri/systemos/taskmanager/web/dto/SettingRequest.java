package com.systemos.web.dto;
import jakarta.validation.constraints.NotBlank;
public record SettingRequest(@NotBlank String value){}
