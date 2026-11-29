package com.systemos.web.dto;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
public record WeeklyReviewRequest(String focus,String win1,String win2,String win3,String challenge,String learned,@Min(1) @Max(5) Integer overall){}
