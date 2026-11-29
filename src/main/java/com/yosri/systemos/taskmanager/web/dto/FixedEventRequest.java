package com.systemos.web.dto;
import com.systemos.domain.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.*;
public record FixedEventRequest(String title,EventKind kind,Instant startsAt,Instant endsAt,Weekday repeatWeekday,LocalDate repeatUntil,String categoryId,Boolean clearCategory){}
