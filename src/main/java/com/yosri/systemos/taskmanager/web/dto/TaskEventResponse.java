package com.systemos.web.dto;

import com.systemos.domain.*;
import java.time.*;

public record TaskEventResponse(String id, String taskId, EventType type, Outcome outcome, Integer actualMinutes, String detail, LocalDate logicalDay, Instant at, long rev) {
 public static TaskEventResponse from(TaskEvent event) { return new TaskEventResponse(event.getId(),event.getTaskId(),event.getType(),event.getOutcome(),event.getActualMinutes(),event.getDetail(),event.getLogicalDay(),event.getAt(),event.getRev()); }
}
