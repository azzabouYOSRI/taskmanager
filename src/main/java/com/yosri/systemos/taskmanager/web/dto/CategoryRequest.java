package com.systemos.web.dto;
import jakarta.validation.constraints.NotBlank;
public record CategoryRequest(String name,String color,Integer sortOrder,Boolean archived){}
