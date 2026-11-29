package com.systemos.domain;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;

@MappedSuperclass
public abstract class SyncedEntity {
    @Column(name = "updated_at", nullable = false)
    protected java.time.Instant updatedAt;

    @Column(nullable = false)
    protected long rev;

    @Column(nullable = false)
    protected boolean deleted;

    protected SyncedEntity() {}

    public java.time.Instant getUpdatedAt() { return updatedAt; }
    public long getRev() { return rev; }
    public boolean isDeleted() { return deleted; }

 public void setSync(java.time.Instant updatedAt, long rev) { this.updatedAt=updatedAt; this.rev=rev; }
 public void markDeleted(java.time.Instant updatedAt, long rev) { this.deleted=true; setSync(updatedAt,rev); }

 public void restore(java.time.Instant updatedAt, long rev) { this.deleted=false; setSync(updatedAt,rev); }
}
