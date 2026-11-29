package com.systemos.web;

import com.systemos.service.SyncService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/sync")
public class SyncController {
    private final SyncService sync;

    public SyncController(SyncService sync) { this.sync = sync; }

    @GetMapping
    public SyncService.SyncResponse changes(@RequestParam(defaultValue = "0") long since,
                                            @RequestParam(defaultValue = "1000") int limit) {
        if (since < 0) throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "since must be non-negative");
        return sync.changes(since, limit);
    }
}
