package com.systemos.domain;

import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="task_template", indexes=@Index(name="idx_task_template_rev", columnList="rev"))
public class TaskTemplate extends SyncedEntity {
 @Id @Column(length=36, nullable=false, updatable=false) private String id;
 @Column(nullable=false) private String name;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="category_id") private Category category;
 @Enumerated(EnumType.STRING) private Size size;
 @Enumerated(EnumType.STRING) private Energy energy;
 @Enumerated(EnumType.STRING) private Commitment commitment;
 private String place;
 @Column(columnDefinition="text") private String notes;
 @Column(name="created_at", nullable=false, updatable=false) private Instant createdAt;
 protected TaskTemplate() {}

 public TaskTemplate(String id,String name,Category category,Size size,Energy energy,Commitment commitment,String place,String notes,Instant createdAt){this.id=id;this.name=name;this.category=category;this.size=size;this.energy=energy;this.commitment=commitment;this.place=place;this.notes=notes;this.createdAt=createdAt;}
 public String getId(){return id;} public String getName(){return name;} public String getCategoryId(){return category==null?null:category.getId();} public Size getSize(){return size;} public Energy getEnergy(){return energy;} public Commitment getCommitment(){return commitment;} public String getPlace(){return place;} public String getNotes(){return notes;}
 public void replace(String name,Category category,Size size,Energy energy,Commitment commitment,String place,String notes){this.name=name;this.category=category;this.size=size;this.energy=energy;this.commitment=commitment;this.place=place;this.notes=notes;}
 public void patch(String name,Category category,boolean categoryProvided,Size size,Energy energy,Commitment commitment,String place,String notes){if(name!=null)this.name=name;if(categoryProvided)this.category=category;if(size!=null)this.size=size;if(energy!=null)this.energy=energy;if(commitment!=null)this.commitment=commitment;if(place!=null)this.place=place;if(notes!=null)this.notes=notes;}

 public Instant getCreatedAt(){return createdAt;}
}
