package com.systemos.web;

import com.systemos.domain.SupportItem;
import com.systemos.service.SupportItemService;
import com.systemos.web.dto.SupportItemRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/support-items")
public class SupportItemController {
    private final SupportItemService service;

    public SupportItemController(SupportItemService service) { this.service = service; }

    @GetMapping
    public List<SupportItem> list() { return service.list(); }

    @PutMapping("/{id}")
    public SupportItem put(@PathVariable String id, @RequestBody SupportItemRequest request) { return service.put(id, request); }

    @PatchMapping("/{id}")
    public SupportItem patch(@PathVariable String id, @RequestBody SupportItemRequest request) { return service.patch(id, request); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) { service.delete(id); }
}
