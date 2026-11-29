package com.systemos.domain;

import jakarta.persistence.*;
@Entity @Table(name="floor_log", indexes={@Index(name="idx_floor_log_day", columnList="day"), @Index(name="idx_floor_log_rev", columnList="rev")})
public class FloorLog extends SyncedEntity {
 @EmbeddedId private FloorLogId id;
 @MapsId("floorItemId") @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="floor_item_id", nullable=false, updatable=false) private FloorItem floorItem;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private FloorMark mark;
 protected FloorLog() {}

 public FloorLog(FloorLogId id,FloorItem floorItem,FloorMark mark){this.id=id;this.floorItem=floorItem;this.mark=mark;}
 public FloorLogId getId(){return id;} public FloorItem getFloorItem(){return floorItem;} public FloorMark getMark(){return mark;} public void setMark(FloorMark mark){this.mark=mark;}

}
