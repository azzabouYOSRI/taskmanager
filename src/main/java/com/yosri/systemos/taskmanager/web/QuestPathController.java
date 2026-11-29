package com.systemos.web;

import com.systemos.service.QuestPathService;
import com.systemos.web.dto.QuestPathRequest;
import com.systemos.web.dto.QuestPathResponse;
import com.systemos.web.dto.QuestPathStepRequest;
import com.systemos.web.dto.QuestPathStepResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/quest-paths")
public class QuestPathController {
    private final QuestPathService service;

    public QuestPathController(QuestPathService service) { this.service = service; }

    @GetMapping
    public List<QuestPathResponse> list() { return service.list(); }

    @PutMapping("/{id}")
    public QuestPathResponse put(@PathVariable String id, @RequestBody QuestPathRequest request) { return service.put(id, request); }

    @PatchMapping("/{id}")
    public QuestPathResponse patch(@PathVariable String id, @RequestBody QuestPathRequest request) { return service.patch(id, request); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) { service.delete(id); }

    @PutMapping("/{pathId}/steps/{stepId}")
    public QuestPathStepResponse putStep(@PathVariable String pathId, @PathVariable String stepId, @RequestBody QuestPathStepRequest request) {
        return service.putStep(pathId, stepId, request);
    }

    @PatchMapping("/{pathId}/steps/{stepId}")
    public QuestPathStepResponse patchStep(@PathVariable String pathId, @PathVariable String stepId, @RequestBody QuestPathStepRequest request) {
        return service.patchStep(pathId, stepId, request);
    }

    @DeleteMapping("/{pathId}/steps/{stepId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteStep(@PathVariable String pathId, @PathVariable String stepId) { service.deleteStep(pathId, stepId); }
}
