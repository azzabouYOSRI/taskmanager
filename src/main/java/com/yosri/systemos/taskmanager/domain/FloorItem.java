package com.systemos.domain;

import jakarta.persistence.*;
@Entity @Table(name="floor_item", indexes=@Index(name="idx_floor_item_rev", columnList="rev"))
public class FloorItem extends SyncedEntity {
 @Id @Column(length=36, nullable=false, updatable=false) private String id;
 @Column(nullable=false) private String title;
 @Column(name="sort_order", nullable=false) private int sortOrder;
 @Column(nullable=false) private boolean active;
 protected FloorItem() {}

 public FloorItem(String id,String title,int sortOrder,boolean active){this.id=id;this.title=title;this.sortOrder=sortOrder;this.active=active;}
 public String getId(){return id;} public String getTitle(){return title;} public int getSortOrder(){return sortOrder;} public boolean isActive(){return active;}
 public void replace(String title,int sortOrder,boolean active){this.title=title;this.sortOrder=sortOrder;this.active=active;}
 public void patch(String title,Integer sortOrder,Boolean active){if(title!=null)this.title=title;if(sortOrder!=null)this.sortOrder=sortOrder;if(active!=null)this.active=active;}

 public void deactivate(){this.active=false;}
}
