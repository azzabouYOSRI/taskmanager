package com.systemos.web.dto;
import com.systemos.domain.*;
import java.time.*;
public record TaskResponse(String id,String title,String notes,TaskState state,LocalDate weekOf,LocalDate todayDate,String categoryId,Boolean important,Boolean urgent,LocalDate dueDate,Size size,Energy energy,int postponedCount,String parentId,Instant completedAt,Instant createdAt,Commitment commitment,String place,long rev,boolean deleted) {
 public static TaskResponse from(Task t) { return new TaskResponse(t.getId(),t.getTitle(),t.getNotes(),t.getState(),t.getWeekOf(),t.getTodayDate(),t.getCategoryId(),t.getImportant(),t.getUrgent(),t.getDueDate(),t.getSize(),t.getEnergy(),t.getPostponedCount(),t.getParentId(),t.getCompletedAt(),t.getCreatedAt(),t.getCommitment(),t.getPlace(),t.getRev(),t.isDeleted()); }
}
