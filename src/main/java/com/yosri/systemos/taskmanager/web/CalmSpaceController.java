package com.systemos.web;

import com.systemos.domain.CalmSpaceEntry;
import com.systemos.service.CalmSpaceService;
import com.systemos.web.dto.CalmSpaceRequest;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/calm-space")
public class CalmSpaceController {
    private final CalmSpaceService service;

    public CalmSpaceController(CalmSpaceService service) { this.service = service; }

    @GetMapping("/{day}")
    public CalmSpaceEntry get(@PathVariable LocalDate day) { return service.get(day); }

    @PutMapping("/{day}")
    public CalmSpaceEntry put(@PathVariable LocalDate day, @RequestBody CalmSpaceRequest request) {
        return service.put(day, request);
    }
}
