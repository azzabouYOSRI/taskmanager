package com.systemos.service;

import com.systemos.domain.SupportPlan;
import com.systemos.repository.TaskRepository;
import com.systemos.repository.SupportPlanRepository;
import com.systemos.web.dto.SupportPlanRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
public class SupportPlanService {
    private final SupportPlanRepository plans;
    private final TaskRepository tasks;
    private final SyncRevisionService revisions;

    public SupportPlanService(SupportPlanRepository plans, TaskRepository tasks, SyncRevisionService revisions) {
        this.plans = plans;
        this.tasks = tasks;
        this.revisions = revisions;
    }

    @Transactional(readOnly = true)
    public List<SupportPlan> list() { return plans.findAllByDeletedFalseOrderByUpdatedAtDesc(); }

    @Transactional
    public SupportPlan put(String id, SupportPlanRequest request) {
        validateId(id);
        validate(request, true);
        validateTask(request.taskId());
        SupportPlan plan = plans.findById(id).orElse(null);
        Instant now = Instant.now();
        if (plan == null) {
            plan = new SupportPlan(id, request.taskId(), request.cue().trim(), request.tryResponse().trim(), clean(request.fallbackResponse()), request.active() == null || request.active());
        } else {
            plan.replace(request.taskId(), request.cue().trim(), request.tryResponse().trim(), clean(request.fallbackResponse()), request.active() == null || request.active());
        }
        plan.restore(now, revisions.nextRev());
        return plans.save(plan);
    }

    @Transactional
    public SupportPlan patch(String id, SupportPlanRequest request) {
        SupportPlan plan = plans.findById(id).filter(x -> !x.isDeleted())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Support plan not found"));
        validate(request, false);
        if (request.taskId() != null) validateTask(request.taskId());
        plan.patch(request.taskId(), trim(request.cue()), trim(request.tryResponse()), request.fallbackResponse(), request.active());
        plan.setSync(Instant.now(), revisions.nextRev());
        return plans.save(plan);
    }

    @Transactional
    public void delete(String id) {
        SupportPlan plan = plans.findById(id).filter(x -> !x.isDeleted())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Support plan not found"));
        plan.markDeleted(Instant.now(), revisions.nextRev());
        plans.save(plan);
    }

    private void validate(SupportPlanRequest request, boolean complete) {
        if (complete && (request.cue() == null || request.cue().isBlank())) bad("cue is required");
        if (complete && (request.tryResponse() == null || request.tryResponse().isBlank())) bad("tryResponse is required");
        if (request.cue() != null && (request.cue().isBlank() || request.cue().length() > 240)) bad("cue must be 1–240 characters");
        if (request.tryResponse() != null && (request.tryResponse().isBlank() || request.tryResponse().length() > 500)) bad("tryResponse must be 1–500 characters");
        if (request.fallbackResponse() != null && request.fallbackResponse().length() > 500) bad("fallbackResponse must be 500 characters or fewer");
        if (request.taskId() != null && !request.taskId().isBlank()) validateId(request.taskId());
    }

    private void validateId(String id) {
        if (id == null || !id.matches("(?i)[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")) bad("id must be a UUID string");
    }
    private void validateTask(String taskId) {
        if (taskId != null && !taskId.isBlank() && tasks.findById(taskId).filter(task -> !task.isDeleted()).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "taskId must refer to an existing task");
        }
    }
    private String trim(String value) { return value == null ? null : value.trim(); }
    private String clean(String value) { return value == null || value.isBlank() ? null : value.trim(); }
    private void bad(String message) { throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, message); }
}
