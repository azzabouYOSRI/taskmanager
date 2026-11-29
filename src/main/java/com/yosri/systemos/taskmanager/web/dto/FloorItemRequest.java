package com.systemos.web.dto;
import jakarta.validation.constraints.NotBlank;
public record FloorItemRequest(String title,Integer sortOrder,Boolean active){}
