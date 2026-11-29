package com.systemos.web;
import com.systemos.domain.TaskTemplate;
import com.systemos.service.CatalogService;
import com.systemos.web.dto.TaskTemplateRequest;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/task-templates")
public class TaskTemplateController {
 private final CatalogService service; public TaskTemplateController(CatalogService service){this.service=service;}
 @GetMapping public List<TaskTemplate> list(){return service.templates();}
 @PutMapping("/{id}") public TaskTemplate put(@PathVariable String id,@RequestBody TaskTemplateRequest req){return service.putTemplate(id,req);}
 @PatchMapping("/{id}") public TaskTemplate patch(@PathVariable String id,@RequestBody TaskTemplateRequest req){return service.patchTemplate(id,req);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable String id){service.deleteTemplate(id);}
}
