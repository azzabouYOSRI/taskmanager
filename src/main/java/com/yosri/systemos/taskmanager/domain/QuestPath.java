package com.systemos.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "quest_path", indexes = @Index(name = "idx_quest_path_rev", columnList = "rev"))
public class QuestPath extends SyncedEntity {
    @Id @Column(length = 36, nullable = false, updatable = false) private String id;
    @Column(nullable = false, length = 120) private String title;
    @Column(columnDefinition = "text") private String description;
    @Column(nullable = false) private boolean active = true;

    protected QuestPath() {}
    public QuestPath(String id, String title, String description, boolean active) { this.id = id; replace(title, description, active); }
    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public boolean isActive() { return active; }
    public void replace(String title, String description, boolean active) { this.title = title; this.description = clean(description); this.active = active; }
    public void patch(String title, String description, Boolean active) {
        if (title != null) this.title = title;
        if (description != null) this.description = clean(description);
        if (active != null) this.active = active;
    }
    private static String clean(String value) { return value == null || value.isBlank() ? null : value.trim(); }
}
