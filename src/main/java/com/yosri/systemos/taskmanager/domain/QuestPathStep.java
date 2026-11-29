package com.systemos.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "quest_path_step", indexes = {
        @Index(name = "idx_quest_path_step_rev", columnList = "rev"),
        @Index(name = "idx_quest_path_step_path", columnList = "path_id")
})
public class QuestPathStep extends SyncedEntity {
    @Id @Column(length = 36, nullable = false, updatable = false) private String id;
    @Column(name = "path_id", length = 36, nullable = false) private String pathId;
    @Column(name = "task_id", length = 36) private String taskId;
    @Column(nullable = false, length = 240) private String title;
    @Column(name = "sort_order", nullable = false) private int sortOrder;

    protected QuestPathStep() {}
    public QuestPathStep(String id, String pathId, String taskId, String title, int sortOrder) {
        this.id = id;
        replace(pathId, taskId, title, sortOrder);
    }
    public String getId() { return id; }
    public String getPathId() { return pathId; }
    public String getTaskId() { return taskId; }
    public String getTitle() { return title; }
    public int getSortOrder() { return sortOrder; }
    public void replace(String pathId, String taskId, String title, int sortOrder) { this.pathId = pathId; this.taskId = clean(taskId); this.title = title; this.sortOrder = sortOrder; }
    public void patch(String taskId, String title, Integer sortOrder) {
        if (taskId != null) this.taskId = clean(taskId);
        if (title != null) this.title = title;
        if (sortOrder != null) this.sortOrder = sortOrder;
    }
    private static String clean(String value) { return value == null || value.isBlank() ? null : value.trim(); }
}
