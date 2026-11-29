package com.systemos.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "support_plan", indexes = {
        @Index(name = "idx_support_plan_rev", columnList = "rev"),
        @Index(name = "idx_support_plan_task", columnList = "task_id")
})
public class SupportPlan extends SyncedEntity {
    @Id
    @Column(length = 36, nullable = false, updatable = false)
    private String id;

    @Column(name = "task_id", length = 36)
    private String taskId;

    @Column(nullable = false, length = 240)
    private String cue;

    @Column(name = "try_response", nullable = false, length = 500)
    private String tryResponse;

    @Column(name = "fallback_response", length = 500)
    private String fallbackResponse;

    @Column(nullable = false)
    private boolean active = true;

    protected SupportPlan() {}

    public SupportPlan(String id, String taskId, String cue, String tryResponse, String fallbackResponse, boolean active) {
        this.id = id;
        replace(taskId, cue, tryResponse, fallbackResponse, active);
    }

    public String getId() { return id; }
    public String getTaskId() { return taskId; }
    public String getCue() { return cue; }
    public String getTryResponse() { return tryResponse; }
    public String getFallbackResponse() { return fallbackResponse; }
    public boolean isActive() { return active; }

    public void replace(String taskId, String cue, String tryResponse, String fallbackResponse, boolean active) {
        this.taskId = clean(taskId);
        this.cue = cue;
        this.tryResponse = tryResponse;
        this.fallbackResponse = clean(fallbackResponse);
        this.active = active;
    }

    public void patch(String taskId, String cue, String tryResponse, String fallbackResponse, Boolean active) {
        if (taskId != null) this.taskId = clean(taskId);
        if (cue != null) this.cue = cue;
        if (tryResponse != null) this.tryResponse = tryResponse;
        if (fallbackResponse != null) this.fallbackResponse = clean(fallbackResponse);
        if (active != null) this.active = active;
    }

    private static String clean(String value) { return value == null || value.isBlank() ? null : value.trim(); }
}
