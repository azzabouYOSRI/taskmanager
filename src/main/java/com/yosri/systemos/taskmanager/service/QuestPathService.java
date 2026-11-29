package com.systemos.service;

import com.systemos.domain.QuestPath;
import com.systemos.domain.QuestPathStep;
import com.systemos.domain.Task;
import com.systemos.repository.QuestPathRepository;
import com.systemos.repository.QuestPathStepRepository;
import com.systemos.repository.TaskRepository;
import com.systemos.web.dto.QuestPathRequest;
import com.systemos.web.dto.QuestPathResponse;
import com.systemos.web.dto.QuestPathStepRequest;
import com.systemos.web.dto.QuestPathStepResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
public class QuestPathService {
    private final QuestPathRepository paths;
    private final QuestPathStepRepository steps;
    private final TaskRepository tasks;
    private final SyncRevisionService revisions;

    public QuestPathService(QuestPathRepository paths, QuestPathStepRepository steps, TaskRepository tasks, SyncRevisionService revisions) {
        this.paths = paths;
        this.steps = steps;
        this.tasks = tasks;
        this.revisions = revisions;
    }

    @Transactional(readOnly = true)
    public List<QuestPathResponse> list() {
        return paths.findAllByDeletedFalseOrderByUpdatedAtDesc().stream().map(this::response).toList();
    }

    @Transactional
    public QuestPathResponse put(String id, QuestPathRequest request) {
        validateId(id);
        validatePath(request, true);
        QuestPath path = paths.findById(id).orElse(null);
        Instant now = Instant.now();
        if (path == null) path = new QuestPath(id, request.title().trim(), clean(request.description()), request.active() == null || request.active());
        else path.replace(request.title().trim(), clean(request.description()), request.active() == null || request.active());
        path.restore(now, revisions.nextRev());
        return response(paths.save(path));
    }

    @Transactional
    public QuestPathResponse patch(String id, QuestPathRequest request) {
        QuestPath path = path(id);
        validatePath(request, false);
        path.patch(trim(request.title()), request.description(), request.active());
        path.setSync(Instant.now(), revisions.nextRev());
        return response(paths.save(path));
    }

    @Transactional
    public QuestPathStepResponse putStep(String pathId, String stepId, QuestPathStepRequest request) {
        validateId(stepId);
        QuestPath path = path(pathId);
        Task task = task(request.taskId());
        String title = request.title() == null || request.title().isBlank() ? (task == null ? null : task.getTitle()) : request.title().trim();
        validateStep(title, request.sortOrder());
        QuestPathStep step = steps.findById(stepId).orElse(null);
        if (step != null && !step.getPathId().equals(pathId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Step ID already belongs to a different quest path");
        }
        int order = request.sortOrder() == null ? steps.findAllByPathIdAndDeletedFalseOrderBySortOrderAscUpdatedAtAsc(pathId).size() : request.sortOrder();
        Instant now = Instant.now();
        if (step == null) step = new QuestPathStep(stepId, pathId, task == null ? null : task.getId(), title, order);
        else step.replace(pathId, task == null ? null : task.getId(), title, order);
        step.restore(now, revisions.nextRev());
        return stepResponse(steps.save(step));
    }

    @Transactional
    public QuestPathStepResponse patchStep(String pathId, String stepId, QuestPathStepRequest request) {
        path(pathId);
        QuestPathStep step = steps.findById(stepId).filter(x -> !x.isDeleted() && x.getPathId().equals(pathId))
                .orElseThrow(() -> notFound("Quest path step"));
        Task task = request.taskId() == null ? null : task(request.taskId());
        String title = request.title() == null ? null : request.title().trim();
        validateStep(title, request.sortOrder());
        step.patch(request.taskId() == null ? null : task == null ? "" : task.getId(), title, request.sortOrder());
        step.setSync(Instant.now(), revisions.nextRev());
        return stepResponse(steps.save(step));
    }

    @Transactional
    public void deleteStep(String pathId, String stepId) {
        path(pathId);
        QuestPathStep step = steps.findById(stepId).filter(x -> !x.isDeleted() && x.getPathId().equals(pathId))
                .orElseThrow(() -> notFound("Quest path step"));
        step.markDeleted(Instant.now(), revisions.nextRev());
        steps.save(step);
    }

    @Transactional
    public void delete(String id) {
        QuestPath path = path(id);
        Instant now = Instant.now();
        for (QuestPathStep step : steps.findAllByPathIdAndDeletedFalseOrderBySortOrderAscUpdatedAtAsc(id)) {
            step.markDeleted(now, revisions.nextRev());
            steps.save(step);
        }
        path.markDeleted(now, revisions.nextRev());
        paths.save(path);
    }

    private QuestPathResponse response(QuestPath path) {
        List<QuestPathStepResponse> pathSteps = steps.findAllByPathIdAndDeletedFalseOrderBySortOrderAscUpdatedAtAsc(path.getId()).stream().map(this::stepResponse).toList();
        return new QuestPathResponse(path.getId(), path.getTitle(), path.getDescription(), path.isActive(), path.getRev(), pathSteps);
    }

    private QuestPathStepResponse stepResponse(QuestPathStep step) {
        return new QuestPathStepResponse(step.getId(), step.getPathId(), step.getTaskId(), step.getTitle(), step.getSortOrder(), step.getRev());
    }

    private QuestPath path(String id) {
        validateId(id);
        return paths.findById(id).filter(x -> !x.isDeleted()).orElseThrow(() -> notFound("Quest path"));
    }

    private Task task(String id) {
        if (id == null || id.isBlank()) return null;
        validateId(id);
        return tasks.findById(id).filter(x -> !x.isDeleted()).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "taskId must refer to an existing task"));
    }

    private void validatePath(QuestPathRequest request, boolean complete) {
        if (complete && (request.title() == null || request.title().isBlank())) bad("title is required");
        if (request.title() != null && (request.title().isBlank() || request.title().length() > 120)) bad("title must be 1–120 characters");
        if (request.description() != null && request.description().length() > 500) bad("description must be 500 characters or fewer");
    }

    private void validateStep(String title, Integer sortOrder) {
        if (title == null || title.isBlank() || title.length() > 240) bad("step title must be 1–240 characters");
        if (sortOrder != null && sortOrder < 0) bad("sortOrder cannot be negative");
    }

    private void validateId(String id) {
        if (id == null || !id.matches("(?i)[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")) bad("id must be a UUID string");
    }
    private String trim(String value) { return value == null ? null : value.trim(); }
    private String clean(String value) { return value == null || value.isBlank() ? null : value.trim(); }
    private void bad(String message) { throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, message); }
    private ResponseStatusException notFound(String label) { return new ResponseStatusException(HttpStatus.NOT_FOUND, label + " not found"); }
}
