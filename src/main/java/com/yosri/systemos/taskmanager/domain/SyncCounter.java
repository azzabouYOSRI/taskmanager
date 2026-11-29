package com.systemos.domain;

import jakarta.persistence.*;
@Entity @Table(name="sync_counter")
public class SyncCounter {
 @Id @Column(nullable=false) private int id = 1;
 @Column(name="last_rev", nullable=false) private long lastRev;
 protected SyncCounter() {}
 public SyncCounter(int id, long lastRev) { this.id=id; this.lastRev=lastRev; }

 public long getLastRev() { return lastRev; }
 public void setLastRev(long lastRev) { this.lastRev=lastRev; }

}
