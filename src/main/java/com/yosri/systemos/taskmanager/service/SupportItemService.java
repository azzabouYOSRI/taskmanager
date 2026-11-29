package com.systemos.service;

import com.systemos.domain.SupportItem;
import com.systemos.domain.SupportKind;
import com.systemos.repository.SupportItemRepository;
import com.systemos.web.dto.SupportItemRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
public class SupportItemService {
    private final SupportItemRepository items;
    private final SyncRevisionService revisions;

    public SupportItemService(SupportItemRepository items, SyncRevisionService revisions) {
        this.items = items;
        this.revisions = revisions;
    }

    @Transactional(readOnly = true)
    public List<SupportItem> list() {
        return items.findAllByDeletedFalseOrderByUpdatedAtDesc();
    }

    @Transactional
    public SupportItem put(String id, SupportItemRequest request) {
        validateId(id);
        String title = request.title();
        validateTitle(title);
        validateNote(request.note());
        SupportKind kind = request.kind() == null ? SupportKind.POWER_UP : request.kind();
        SupportItem item = items.findById(id).orElse(null);
        Instant now = Instant.now();
        if (item == null) {
            item = new SupportItem(id, title.trim(), normalizeNote(request.note()), kind, request.active() == null || request.active());
        } else {
            item.replace(title.trim(), normalizeNote(request.note()), kind, request.active() == null || request.active());
        }
        item.restore(now, revisions.nextRev());
        return items.save(item);
    }

    @Transactional
    public SupportItem patch(String id, SupportItemRequest request) {
        SupportItem item = items.findById(id).filter(x -> !x.isDeleted())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Support item not found"));
        if (request.title() != null) validateTitle(request.title());
        if (request.note() != null) validateNote(request.note());
        item.patch(request.title() == null ? null : request.title().trim(), request.note() == null ? null : normalizeNote(request.note()), request.kind(), request.active());
        item.setSync(Instant.now(), revisions.nextRev());
        return items.save(item);
    }

    @Transactional
    public void delete(String id) {
        SupportItem item = items.findById(id).filter(x -> !x.isDeleted())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Support item not found"));
        item.markDeleted(Instant.now(), revisions.nextRev());
        items.save(item);
    }

    private void validateId(String id) {
        if (id == null || !id.matches("(?i)[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "id must be a UUID string");
        }
    }

    private void validateTitle(String title) {
        if (title == null || title.isBlank()) throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "title is required");
        if (title.length() > 160) throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "title must be 160 characters or fewer");
    }

    private void validateNote(String note) {
        if (note != null && note.length() > 500) throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "note must be 500 characters or fewer");
    }

    private String normalizeNote(String note) { return note == null || note.isBlank() ? null : note.trim(); }
}
