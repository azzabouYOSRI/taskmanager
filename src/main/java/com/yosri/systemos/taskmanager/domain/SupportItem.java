package com.systemos.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "support_item", indexes = @Index(name = "idx_support_item_rev", columnList = "rev"))
public class SupportItem extends SyncedEntity {
    @Id
    @Column(length = 36, nullable = false, updatable = false)
    private String id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "text")
    private String note;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SupportKind kind;

    @Column(nullable = false)
    private boolean active = true;

    protected SupportItem() {}

    public SupportItem(String id, String title, String note, SupportKind kind, boolean active) {
        this.id = id;
        replace(title, note, kind, active);
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getNote() { return note; }
    public SupportKind getKind() { return kind; }
    public boolean isActive() { return active; }

    public void replace(String title, String note, SupportKind kind, boolean active) {
        this.title = title;
        this.note = note;
        this.kind = kind;
        this.active = active;
    }

    public void patch(String title, String note, SupportKind kind, Boolean active) {
        if (title != null) this.title = title;
        if (note != null) this.note = note;
        if (kind != null) this.kind = kind;
        if (active != null) this.active = active;
    }
}
