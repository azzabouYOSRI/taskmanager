package com.systemos.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@org.hibernate.annotations.Immutable
@Table(name="task_event", indexes={@Index(name="idx_task_event_task_at", columnList="task_id, at"), @Index(name="idx_task_event_rev", columnList="rev")})
public class TaskEvent {
 @Id @Column(length=36, nullable=false, updatable=false) private String id;
 @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="task_id", nullable=false, updatable=false) private Task task;
 @Enumerated(EnumType.STRING) @Column(nullable=false, updatable=false) private EventType type;
 @Enumerated(EnumType.STRING) @Column(updatable=false) private Outcome outcome;
 @Column(name="actual_minutes", updatable=false) private Integer actualMinutes;
 @Column(columnDefinition="text", updatable=false) private String detail;
 @Column(name="logical_day", nullable=false, updatable=false) private LocalDate logicalDay;
 @Column(nullable=false, updatable=false) private Instant at;
 @Column(nullable=false, updatable=false) private long rev;
 protected TaskEvent() {}
 public String getId() { return id; }
 public String getTaskId() { return task.getId(); }
 public EventType getType() { return type; }
 public Outcome getOutcome() { return outcome; }
 public Integer getActualMinutes() { return actualMinutes; }
 public String getDetail() { return detail; }
 public LocalDate getLogicalDay() { return logicalDay; }
 public Instant getAt() { return at; }
 public long getRev() { return rev; }

 public TaskEvent(String id, Task task, EventType type, Outcome outcome, Integer actualMinutes, String detail, LocalDate logicalDay, Instant at, long rev) { this.id=id; this.task=task; this.type=type; this.outcome=outcome; this.actualMinutes=actualMinutes; this.detail=detail; this.logicalDay=logicalDay; this.at=at; this.rev=rev; }


}
