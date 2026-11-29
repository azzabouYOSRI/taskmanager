package com.systemos.web;

import com.systemos.domain.TaskState;
import com.systemos.service.TaskService;
import com.systemos.web.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.*;

@RestController @RequestMapping("/api/tasks")
public class TaskController {
 private final TaskService tasks;
 public TaskController(TaskService tasks){this.tasks=tasks;}
 @GetMapping public List<TaskResponse> list(@RequestParam(required=false) TaskState state,@RequestParam(required=false) LocalDate weekOf,@RequestParam(required=false) LocalDate todayDate,@RequestParam(required=false) String categoryId){return tasks.list(state,weekOf,todayDate,categoryId);}
 @GetMapping("/{id}") public TaskResponse get(@PathVariable String id){return tasks.get(id);}
 @PutMapping("/{id}") public ResponseEntity<TaskResponse> put(@PathVariable String id,@Valid @RequestBody CreateTaskRequest req){return ResponseEntity.status(HttpStatus.OK).body(tasks.put(id,req));}
 @PatchMapping("/{id}") public TaskResponse patch(@PathVariable String id,@Valid @RequestBody TaskPatchRequest req){return tasks.patch(id,req);}
 @PostMapping("/{id}/triage") public TaskResponse triage(@PathVariable String id,@Valid @RequestBody TriageRequest req){return tasks.triage(id,req);}
 @PostMapping("/{id}/plan") public TaskService.CommandResult plan(@PathVariable String id,@Valid @RequestBody PlanRequest req){return tasks.plan(id,req);}
 @PostMapping("/{id}/unplan") public TaskResponse unplan(@PathVariable String id,@Valid @RequestBody CommandRequest req,@RequestParam(defaultValue="true") boolean clearWeek){return tasks.unplan(id,req,clearWeek);}
 @PostMapping("/{id}/postpone") public TaskService.CommandResult postpone(@PathVariable String id,@Valid @RequestBody CommandRequest req){return tasks.postpone(id,req);}
 @PostMapping({"/{id}/outcome","/{id}/complete"}) public TaskService.OutcomeResult outcome(@PathVariable String id,@Valid @RequestBody OutcomeRequest req){return tasks.outcome(id,req);}
 @PostMapping("/{id}/drop") public TaskResponse drop(@PathVariable String id,@Valid @RequestBody CommandRequest req){return tasks.drop(id,req);}
 @PostMapping("/{id}/reopen") public TaskResponse reopen(@PathVariable String id,@Valid @RequestBody CommandRequest req){return tasks.reopen(id,req);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable String id){tasks.delete(id);}
 @GetMapping("/{id}/events") public List<TaskEventResponse> events(@PathVariable String id){return tasks.eventsForTask(id);}
}
