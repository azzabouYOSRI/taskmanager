package com.systemos.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "category", indexes = @Index(name = "idx_category_rev", columnList = "rev"))
public class Category extends SyncedEntity {
    @Id @Column(length = 36, nullable = false, updatable = false) private String id;
    @Column(nullable = false) private String name;
    private String color;
    @Column(name = "sort_order", nullable = false) private int sortOrder;
    @Column(nullable = false) private boolean archived;
    protected Category() {}
    public String getId() { return id; }

 public Category(String id, String name, String color, int sortOrder) { this.id=id; this.name=name; this.color=color; this.sortOrder=sortOrder; }
 public String getName() { return name; } public String getColor() { return color; } public int getSortOrder() { return sortOrder; } public boolean isArchived() { return archived; }
 public void replace(String name, String color, int sortOrder) { this.name=name; this.color=color; this.sortOrder=sortOrder; }
 public void patch(String name, String color, Integer sortOrder, Boolean archived) { if(name!=null)this.name=name; if(color!=null)this.color=color; if(sortOrder!=null)this.sortOrder=sortOrder; if(archived!=null)this.archived=archived; }
 public void archive() { this.archived=true; }

}
