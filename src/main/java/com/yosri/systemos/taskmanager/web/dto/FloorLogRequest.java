package com.systemos.web.dto;
import com.systemos.domain.FloorMark;
import jakarta.validation.constraints.NotNull;
public record FloorLogRequest(@NotNull FloorMark mark){}
