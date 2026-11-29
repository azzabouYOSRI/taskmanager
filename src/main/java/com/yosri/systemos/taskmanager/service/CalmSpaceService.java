package com.systemos.service;

import com.systemos.domain.CalmSpaceEntry;
import com.systemos.repository.CalmSpaceEntryRepository;
import com.systemos.web.dto.CalmSpaceRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;

@Service
public class CalmSpaceService {
    private final CalmSpaceEntryRepository entries;
    private final SyncRevisionService revisions;

    public CalmSpaceService(CalmSpaceEntryRepository entries, SyncRevisionService revisions) {
        this.entries = entries;
        this.revisions = revisions;
    }

    @Transactional(readOnly = true)
    public CalmSpaceEntry get(LocalDate day) {
        return entries.findById(day).filter(entry -> !entry.isDeleted()).orElse(null);
    }

    @Transactional
    public CalmSpaceEntry put(LocalDate day, CalmSpaceRequest request) {
        CalmSpaceEntry entry = entries.findById(day).orElseGet(() -> new CalmSpaceEntry(day));
        entry.update(request.mood(), request.morningAnchor(), request.eveningRelease(), request.triggerMoment(),
                request.physicalSensation(), request.reframedThought(), request.copingTools(), request.affirmation(),
                request.kindToSelf(), request.reachedOut());
        entry.restore(Instant.now(), revisions.nextRev());
        return entries.save(entry);
    }
}
