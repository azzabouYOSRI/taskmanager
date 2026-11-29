package com.systemos.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;
@Embeddable
public class FloorLogId implements Serializable {
 @Column(name="floor_item_id", length=36, nullable=false) private String floorItemId;
 @Column(name="day", nullable=false) private LocalDate day;
 protected FloorLogId() {}
 public FloorLogId(String floorItemId, LocalDate day) { this.floorItemId=floorItemId; this.day=day; }
 @Override public boolean equals(Object o) { if (this==o) return true; if (!(o instanceof FloorLogId x)) return false; return Objects.equals(floorItemId,x.floorItemId) && Objects.equals(day,x.day); }
 @Override public int hashCode() { return Objects.hash(floorItemId,day); }
 public String getFloorItemId(){return floorItemId;} public LocalDate getDay(){return day;}
}
