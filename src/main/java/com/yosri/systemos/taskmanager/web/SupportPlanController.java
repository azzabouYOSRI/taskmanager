package com.systemos.web;

import com.systemos.domain.SupportPlan;
import com.systemos.service.SupportPlanService;
import com.systemos.web.dto.SupportPlanRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/support-plans")
public class SupportPlanController {
    private final SupportPlanService service;

    public SupportPlanController(SupportPlanService service) { this.service = service; }

    @GetMapping
    public List<SupportPlan> list() { return service.list(); }

    @PutMapping("/{id}")
    public SupportPlan put(@PathVariable String id, @RequestBody SupportPlanRequest request) { return service.put(id, request); }

    @PatchMapping("/{id}")
    public SupportPlan patch(@PathVariable String id, @RequestBody SupportPlanRequest request) { return service.patch(id, request); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) { service.delete(id); }
}
