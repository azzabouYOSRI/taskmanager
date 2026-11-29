package com.systemos.service;

import com.systemos.domain.*;
import com.systemos.repository.*;
import com.systemos.web.dto.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.*;
import java.util.*;

@Service
public class TaskService {
 private final TaskRepository tasks; private final TaskEventRepository events; private final CategoryRepository categories;
 private final SyncRevisionService revisions; private final LogicalDayService logicalDays; private final AppSettingRepository settings;
 public TaskService(TaskRepository tasks,TaskEventRepository events,CategoryRepository categories,SyncRevisionService revisions,LogicalDayService logicalDays,AppSettingRepository settings){this.tasks=tasks;this.events=events;this.categories=categories;this.revisions=revisions;this.logicalDays=logicalDays;this.settings=settings;}
 @Transactional(readOnly=true) public List<TaskResponse> list(TaskState state,LocalDate weekOf,LocalDate todayDate,String categoryId){return tasks.findAllByDeletedFalse().stream().filter(t->state==null||t.getState()==state).filter(t->weekOf==null||weekOf.equals(t.getWeekOf())).filter(t->todayDate==null||todayDate.equals(t.getTodayDate())).filter(t->categoryId==null||categoryId.equals(t.getCategoryId())).map(TaskResponse::from).toList();}
 @Transactional(readOnly=true) public TaskResponse get(String id){return TaskResponse.from(active(id));}
 @Transactional(readOnly=true) public List<TaskResponse> inbox(){return tasks.findAllByDeletedFalse().stream().filter(t->t.getState()==TaskState.INBOX).map(TaskResponse::from).toList();}
 @Transactional
 public TaskResponse put(String id,CreateTaskRequest req){
  requireUuid(id,"id");requireUuid(req.eventId(),"eventId");
  Optional<Task> found=tasks.findById(id);
  if(found.isPresent()&&!found.get().isDeleted()){
   Task current=found.get();if(duplicate(req.eventId(),current))return TaskResponse.from(current);
   current.updateTitle(req.title().trim());current.setNotes(req.notes());current.setSync(Instant.now(),revisions.nextRev());tasks.save(current);
   event(current,req.eventId(),EventType.EDITED,null,null,"Task replaced");return TaskResponse.from(current);
  }
  if(found.isPresent())throw new ResponseStatusException(HttpStatus.CONFLICT,"Deleted task id cannot be reused");
  Instant now=Instant.now();Task t=new Task(id,req.title().trim(),now);t.setNotes(req.notes());t.setSync(now,revisions.nextRev());tasks.save(t);
  event(t,req.eventId(),EventType.CREATED,null,null,"Task created");return TaskResponse.from(t);
 }
 @Transactional public TaskResponse patch(String id,TaskPatchRequest req){Task t=activeForUpdate(id);if(duplicate(req.eventId(),t))return TaskResponse.from(t);checkRev(t,req.expectedRev());
  if(req.title()!=null&&req.title().isBlank())throw bad("title cannot be blank");
  rejectSetAndClear(req.notes(),req.clearNotes(),"notes");rejectSetAndClear(req.categoryId(),req.clearCategory(),"categoryId");
  rejectSetAndClear(req.size(),req.clearSize(),"size");rejectSetAndClear(req.energy(),req.clearEnergy(),"energy");
  rejectSetAndClear(req.important(),req.clearImportant(),"important");rejectSetAndClear(req.urgent(),req.clearUrgent(),"urgent");rejectSetAndClear(req.dueDate(),req.clearDueDate(),"dueDate");
  rejectSetAndClear(req.commitment(),req.clearCommitment(),"commitment");rejectSetAndClear(req.place(),req.clearPlace(),"place");
  boolean catSet=Boolean.TRUE.equals(req.clearCategory())||req.categoryId()!=null;
  Category cat=req.categoryId()==null?null:category(req.categoryId()); Instant now=Instant.now();
  t.patch(req.title()==null?null:req.title().trim(),Boolean.TRUE.equals(req.clearNotes())?null:req.notes(),Boolean.TRUE.equals(req.clearNotes())||req.notes()!=null,
    cat,catSet,Boolean.TRUE.equals(req.clearSize())?null:req.size(),Boolean.TRUE.equals(req.clearSize())||req.size()!=null,
    Boolean.TRUE.equals(req.clearEnergy())?null:req.energy(),Boolean.TRUE.equals(req.clearEnergy())||req.energy()!=null,
    Boolean.TRUE.equals(req.clearImportant())?null:req.important(),Boolean.TRUE.equals(req.clearImportant())||req.important()!=null,
    Boolean.TRUE.equals(req.clearUrgent())?null:req.urgent(),Boolean.TRUE.equals(req.clearUrgent())||req.urgent()!=null,
    Boolean.TRUE.equals(req.clearDueDate())?null:req.dueDate(),Boolean.TRUE.equals(req.clearDueDate())||req.dueDate()!=null,
    Boolean.TRUE.equals(req.clearCommitment())?null:req.commitment(),Boolean.TRUE.equals(req.clearCommitment())||req.commitment()!=null,
    Boolean.TRUE.equals(req.clearPlace())?null:req.place(),Boolean.TRUE.equals(req.clearPlace())||req.place()!=null,now,revisions.nextRev());
  tasks.save(t);event(t,req.eventId(),EventType.EDITED,null,null,"Task edited");return TaskResponse.from(t);}
 @Transactional public TaskResponse triage(String id,TriageRequest req){Task t=activeForUpdate(id);if(duplicate(req.eventId(),t))return TaskResponse.from(t);checkRev(t,req.expectedRev());requireState(t,TaskState.INBOX);Instant now=Instant.now();t.triage(req.categoryId()==null?null:category(req.categoryId()),req.important(),req.urgent(),req.size(),req.energy(),req.place(),now,revisions.nextRev());tasks.save(t);event(t,req.eventId(),EventType.TRIAGED,null,null,"Task triaged");return TaskResponse.from(t);}
 @Transactional public CommandResult plan(String id,PlanRequest req){Task t=activeForUpdate(id);if(duplicate(req.eventId(),t))return new CommandResult(TaskResponse.from(t),false,false);checkRev(t,req.expectedRev());requireState(t,TaskState.OPEN);
  if(req.weekOf()==null&&req.todayDate()==null)throw bad("weekOf or todayDate is required");if(req.weekOf()!=null&&req.weekOf().getDayOfWeek()!=DayOfWeek.MONDAY)throw bad("weekOf must be a Monday");if(req.weekOf()!=null&&req.todayDate()!=null&&!req.todayDate().with(DayOfWeek.MONDAY).equals(req.weekOf()))throw bad("todayDate must belong to weekOf");
  LocalDate effectiveWeek=req.weekOf()!=null?req.weekOf():t.getWeekOf();
  if(req.todayDate()!=null&&effectiveWeek==null)throw bad("A task must be placed in a week before it can be picked for a day");
  if(req.todayDate()!=null&&!req.todayDate().with(DayOfWeek.MONDAY).equals(effectiveWeek))throw bad("todayDate must belong to the task's week");
  int cap=settings.findById("today_cap").map(s->Integer.parseInt(s.getValue())).orElse(3);long scheduled=req.todayDate()==null?0:tasks.countByTodayDateAndStateAndDeletedFalse(req.todayDate(),TaskState.OPEN);if(req.todayDate()!=null&&req.todayDate().equals(t.getTodayDate()))scheduled--;boolean warning=req.todayDate()!=null&&!req.todayDate().equals(t.getTodayDate())&&scheduled>=cap;
  if(warning&&!req.override())throw new com.systemos.web.TodayCapExceededException();
  Instant now=Instant.now();t.plan(effectiveWeek,req.todayDate(),now,revisions.nextRev());tasks.save(t);event(t,req.eventId(),EventType.PLANNED,null,null,req.override()?"Planned with cap override":null);return new CommandResult(TaskResponse.from(t),warning,false);}
 @Transactional public TaskResponse unplan(String id,CommandRequest req,boolean clearWeek){Task t=activeForUpdate(id);if(duplicate(req.eventId(),t))return TaskResponse.from(t);checkRev(t,req.expectedRev());requireState(t,TaskState.OPEN);Instant now=Instant.now();t.unplan(clearWeek,now,revisions.nextRev());tasks.save(t);event(t,req.eventId(),EventType.PLANNED,null,null,"unplan");return TaskResponse.from(t);}
 @Transactional public CommandResult postpone(String id,CommandRequest req){Task t=activeForUpdate(id);if(duplicate(req.eventId(),t))return new CommandResult(TaskResponse.from(t),false,t.getPostponedCount()>=3);checkRev(t,req.expectedRev());requireState(t,TaskState.OPEN);if(t.getTodayDate()==null&&t.getWeekOf()==null)throw conflict(t,"Postpone requires a planned task");Instant now=Instant.now();t.postpone();t.setSync(now,revisions.nextRev());tasks.save(t);event(t,req.eventId(),EventType.POSTPONED,null,null,req.detail());return new CommandResult(TaskResponse.from(t),false,t.getPostponedCount()>=3);}
 @Transactional public OutcomeResult outcome(String id,OutcomeRequest req){Task t=activeForUpdate(id);if(duplicate(req.eventId(),t))return new OutcomeResult(TaskResponse.from(t),null);checkRev(t,req.expectedRev());requireState(t,TaskState.OPEN);if(req.actualMinutes()!=null&&req.actualMinutes()<0)throw bad("actualMinutes must be non-negative");Instant now=Instant.now();TaskResponse follow=null;
  if(req.outcome()==Outcome.NOT_TODAY){if(req.postponedEventId()==null)throw bad("postponedEventId is required for NOT_TODAY");requireUuid(req.postponedEventId(),"postponedEventId");if(req.eventId().equals(req.postponedEventId())||events.existsById(req.postponedEventId()))throw new ResponseStatusException(HttpStatus.CONFLICT,"postponedEventId is already in use");t.postpone();t.setSync(now,revisions.nextRev());tasks.save(t);event(t,req.postponedEventId(),EventType.POSTPONED,null,null,req.detail());}
  else {t.markDone(now,now,revisions.nextRev()); if(req.outcome()==Outcome.PARTIAL){if(req.followUpId()==null||req.followUpEventId()==null||req.followUpTitle()==null||req.followUpTitle().isBlank())throw bad("follow-up id, event id and title are required");requireUuid(req.followUpId(),"followUpId");requireUuid(req.followUpEventId(),"followUpEventId");Task child=new Task(req.followUpId(),req.followUpTitle().trim(),now);child.updateState(TaskState.OPEN,null,null,null);child.setCategory(t.getCategoryId()==null?null:category(t.getCategoryId()));child.setParent(t);child.setSync(now,revisions.nextRev());tasks.save(child);event(child,req.followUpEventId(),EventType.CREATED,null,null,"Follow-up from partial outcome");follow=TaskResponse.from(child);}}
  tasks.save(t);event(t,req.eventId(),EventType.OUTCOME,req.outcome(),req.actualMinutes(),req.detail());return new OutcomeResult(TaskResponse.from(t),follow);}
 @Transactional public TaskResponse drop(String id,CommandRequest req){Task t=activeForUpdate(id);if(duplicate(req.eventId(),t))return TaskResponse.from(t);checkRev(t,req.expectedRev());if(t.getState()!=TaskState.OPEN&&t.getState()!=TaskState.INBOX)throw conflict(t,"Drop is allowed from INBOX or OPEN");Instant now=Instant.now();t.markDropped(now,revisions.nextRev());tasks.save(t);event(t,req.eventId(),EventType.DROPPED,null,null,req.detail());return TaskResponse.from(t);}
 @Transactional public TaskResponse reopen(String id,CommandRequest req){Task t=activeForUpdate(id);if(duplicate(req.eventId(),t))return TaskResponse.from(t);checkRev(t,req.expectedRev());if(t.getState()!=TaskState.DONE&&t.getState()!=TaskState.DROPPED)throw conflict(t,"Reopen is allowed from DONE or DROPPED");Instant now=Instant.now();t.reopen(now,revisions.nextRev());tasks.save(t);event(t,req.eventId(),EventType.REOPENED,null,null,req.detail()==null?"undo":req.detail());return TaskResponse.from(t);}
 @Transactional public void delete(String id){Task t=activeForUpdate(id);Instant now=Instant.now();t.softDelete(now,revisions.nextRev());tasks.save(t);}
 @Transactional(readOnly=true) public List<TaskEventResponse> eventsForTask(String id){active(id);return events.findAllByTask_IdOrderByAtAsc(id).stream().map(TaskEventResponse::from).toList();}
 @Transactional(readOnly=true) public List<TaskEventResponse> eventsForDay(LocalDate day){return events.findAllByLogicalDayOrderByAtAsc(day).stream().map(TaskEventResponse::from).toList();}
 private void event(Task t,String eventId,EventType type,Outcome outcome,Integer minutes,String detail){requireUuid(eventId,"eventId");events.save(new TaskEvent(eventId,t,type,outcome,minutes,detail,logicalDays.today(),Instant.now(),revisions.nextRev()));}
 private boolean duplicate(String eventId,Task t){if(eventId==null)return false;return events.findById(eventId).map(e->{if(!e.getTaskId().equals(t.getId()))throw new ResponseStatusException(HttpStatus.CONFLICT,"eventId already belongs to another task");return true;}).orElse(false);}
 private void requireState(Task t,TaskState state){if(t.getState()!=state)throw conflict(t,"Command requires state "+state);}
 private void checkRev(Task t,Long expected){if(expected!=null&&expected!=t.getRev())throw conflict(t,"rev mismatch; current state="+t.getState()+", current rev="+t.getRev());}
 private ResponseStatusException conflict(Task t,String msg){return new ResponseStatusException(HttpStatus.CONFLICT,msg+"; current state="+t.getState());}
 private ResponseStatusException bad(String msg){return new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,msg);}
 private void rejectSetAndClear(Object value,Boolean clear,String field){if(value!=null&&Boolean.TRUE.equals(clear))throw bad("provide either "+field+" or clear"+Character.toUpperCase(field.charAt(0))+field.substring(1)+", not both");}
 private void requireUuid(String value,String field){if(value==null||!value.matches("(?i)[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}"))throw bad(field+" must be a UUID string");}
 private Task active(String id){return tasks.findByIdAndDeletedFalse(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Task not found"));}
 private Task activeForUpdate(String id){return tasks.lockActiveById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Task not found"));}
 private Category category(String id){return categories.findById(id).filter(c->!c.isDeleted()).orElseThrow(()->new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,"Category not found"));}
 public record CommandResult(TaskResponse task,boolean todayCapWarning,boolean needsDecision){}
 public record OutcomeResult(TaskResponse task,TaskResponse followUp){}
}
