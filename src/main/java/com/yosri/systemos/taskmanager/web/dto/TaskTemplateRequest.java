package com.systemos.web.dto;
import com.systemos.domain.*;
import jakarta.validation.constraints.NotBlank;
public record TaskTemplateRequest(String name,String categoryId,Size size,Energy energy,Commitment commitment,String place,String notes,Boolean clearCategory){}
