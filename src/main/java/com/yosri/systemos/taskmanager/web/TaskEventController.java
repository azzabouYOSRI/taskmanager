package com.systemos.web;
import com.systemos.service.TaskService;
import com.systemos.web.dto.TaskEventResponse;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
@RestController @RequestMapping("/api/task-events")
public class TaskEventController {
 private final TaskService service; public TaskEventController(TaskService service){this.service=service;}
 @GetMapping public List<TaskEventResponse> list(@RequestParam(required=false) String taskId,@RequestParam(required=false) LocalDate day){if((taskId==null)==(day==null))throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST,"Provide exactly one of taskId or day");return taskId!=null?service.eventsForTask(taskId):service.eventsForDay(day);}
}
