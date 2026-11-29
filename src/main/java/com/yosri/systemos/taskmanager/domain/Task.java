package com.systemos.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "task", indexes = {
 @Index(name="idx_task_state_deleted", columnList="state, deleted"),
 @Index(name="idx_task_today_date", columnList="today_date"),
 @Index(name="idx_task_week_of", columnList="week_of"),
 @Index(name="idx_task_rev", columnList="rev")})
public class Task extends SyncedEntity {
 @Id @Column(length=36, nullable=false, updatable=false) private String id;
 @Column(nullable=false) private String title;
 @Column(columnDefinition="text") private String notes;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private TaskState state = TaskState.INBOX;
 @Column(name="week_of") private LocalDate weekOf;
 @Column(name="today_date") private LocalDate todayDate;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="category_id") private Category category;
 private Boolean important;
 private Boolean urgent;
 @Column(name="due_date") private LocalDate dueDate;
 @Enumerated(EnumType.STRING) private Size size;
 @Enumerated(EnumType.STRING) private Energy energy;
 @Column(name="postponed_count", nullable=false) private int postponedCount;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="parent_id") private Task parent;
 @Column(name="completed_at") private Instant completedAt;
 @Column(name="created_at", nullable=false, updatable=false) private Instant createdAt;
 // Added in stage 2–3
 @Enumerated(EnumType.STRING) private Commitment commitment;
 private String place;
 // Added in stage 4
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="template_id") private TaskTemplate template;
 protected Task() {}
 public String getId() { return id; }
 public String getTitle() { return title; }
 public TaskState getState() { return state; }

 public Task(String id, String title, Instant createdAt) { this.id=id; this.title=title; this.createdAt=createdAt; this.state=TaskState.INBOX; this.postponedCount=0; }
 public LocalDate getTodayDate() { return todayDate; }
 public LocalDate getWeekOf() { return weekOf; }
 public int getPostponedCount() { return postponedCount; }
 public void updateTitle(String title) { this.title=title; }
 public void updateNotes(String notes) { this.notes=notes; }
 public void updateState(TaskState state, LocalDate weekOf, LocalDate todayDate, Instant completedAt) { this.state=state; this.weekOf=weekOf; this.todayDate=todayDate; this.completedAt=completedAt; }
 public void postpone() { this.postponedCount++; this.todayDate=null; }
 public void setImportant(Boolean important) { this.important=important; }
 public void setDueDate(LocalDate dueDate) { this.dueDate=dueDate; }
 public void setSize(Size size) { this.size=size; }
 public void setEnergy(Energy energy) { this.energy=energy; }
 public void setCategory(Category category) { this.category=category; }
 public void setParent(Task parent) { this.parent=parent; }
 public void setSync(java.time.Instant updatedAt, long rev) { this.updatedAt=updatedAt; this.rev=rev; }
 public void softDelete(java.time.Instant updatedAt, long rev) { this.deleted=true; setSync(updatedAt,rev); }

 public String getNotes() { return notes; }
 public java.time.LocalDate getDueDate() { return dueDate; }
 public Instant getCompletedAt() { return completedAt; }
 public Boolean getImportant() { return important; }
 public Boolean getUrgent() { return urgent; }
 public Size getSize() { return size; }
 public Energy getEnergy() { return energy; }
 public void setNotes(String notes) { this.notes=notes; }
 public void setCompletedAt(Instant completedAt) { this.completedAt=completedAt; }

 public String getCategoryId() { return category == null ? null : category.getId(); }
 public String getParentId() { return parent == null ? null : parent.getId(); }
 public Commitment getCommitment() { return commitment; }
 public String getPlace() { return place; }
 public String getCreatedAtIso() { return createdAt == null ? null : createdAt.toString(); }
 public Instant getCreatedAt() { return createdAt; }
 public void triage(Category category, Boolean important, Boolean urgent, Size size, Energy energy, String place, Instant updatedAt, long rev) {
  if (state != TaskState.INBOX) throw new IllegalStateException("Only inbox tasks can be triaged");
  this.category=category; this.important=important; this.urgent=urgent; this.size=size; this.energy=energy; this.place=place;
  this.state=TaskState.OPEN; this.weekOf=null; this.todayDate=null; this.completedAt=null; setSync(updatedAt,rev);
 }
 public void plan(LocalDate weekOf, LocalDate todayDate, Instant updatedAt, long rev) {
  if (state != TaskState.OPEN) throw new IllegalStateException("Only open tasks can be planned");
  // A task picked for a day stays in its weekly plan.
  if (weekOf != null) this.weekOf=weekOf;
  this.todayDate=todayDate; this.completedAt=null; setSync(updatedAt,rev);
 }
 public void markDone(Instant at, Instant updatedAt, long rev) { this.state=TaskState.DONE; this.weekOf=null; this.todayDate=null; this.completedAt=at; setSync(updatedAt,rev); }
 public void markDropped(Instant updatedAt, long rev) { this.state=TaskState.DROPPED; this.weekOf=null; this.todayDate=null; this.completedAt=null; setSync(updatedAt,rev); }
 public void reopen(Instant updatedAt, long rev) { this.state=TaskState.OPEN; this.weekOf=null; this.todayDate=null; this.completedAt=null; setSync(updatedAt,rev); }
 public void patch(String title, String notes, boolean notesProvided, Category category, boolean categoryProvided,
                   Size size, boolean sizeProvided, Energy energy, boolean energyProvided,
                   Boolean important, boolean importantProvided, Boolean urgent, boolean urgentProvided, LocalDate dueDate, boolean dueDateProvided,
                   Commitment commitment, boolean commitmentProvided, String place, boolean placeProvided,
                   Instant updatedAt, long rev) {
  if(title!=null) this.title=title; if(notesProvided) this.notes=notes; if(categoryProvided) this.category=category;
  if(sizeProvided) this.size=size; if(energyProvided) this.energy=energy; if(importantProvided) this.important=important; if(urgentProvided) this.urgent=urgent;
  if(dueDateProvided) this.dueDate=dueDate; if(commitmentProvided) this.commitment=commitment; if(placeProvided) this.place=place; setSync(updatedAt,rev);
 }
 public void unplan(boolean clearWeek, Instant updatedAt, long rev) { if(clearWeek) this.weekOf=null; this.todayDate=null; setSync(updatedAt,rev); }

}
