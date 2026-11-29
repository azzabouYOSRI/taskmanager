package com.systemos.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
@Entity @Table(name="fixed_event", indexes=@Index(name="idx_fixed_event_rev", columnList="rev"))
public class FixedEvent extends SyncedEntity {
 @Id @Column(length=36, nullable=false, updatable=false) private String id;
 @Column(nullable=false) private String title;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private EventKind kind;
 @Column(name="starts_at", nullable=false) private Instant startsAt;
 @Column(name="ends_at") private Instant endsAt;
 @Enumerated(EnumType.STRING) @Column(name="repeat_weekday") private Weekday repeatWeekday;
 @Column(name="repeat_until") private LocalDate repeatUntil;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="category_id") private Category category;
 protected FixedEvent() {}

 public FixedEvent(String id,String title,EventKind kind,Instant startsAt,Instant endsAt,Weekday repeatWeekday,LocalDate repeatUntil,Category category){this.id=id;this.title=title;this.kind=kind;this.startsAt=startsAt;this.endsAt=endsAt;this.repeatWeekday=repeatWeekday;this.repeatUntil=repeatUntil;this.category=category;}
 public String getId(){return id;} public String getTitle(){return title;} public EventKind getKind(){return kind;} public Instant getStartsAt(){return startsAt;} public Instant getEndsAt(){return endsAt;} public Weekday getRepeatWeekday(){return repeatWeekday;} public LocalDate getRepeatUntil(){return repeatUntil;} public String getCategoryId(){return category==null?null:category.getId();}
 public void replace(String title,EventKind kind,Instant startsAt,Instant endsAt,Weekday repeatWeekday,LocalDate repeatUntil,Category category){this.title=title;this.kind=kind;this.startsAt=startsAt;this.endsAt=endsAt;this.repeatWeekday=repeatWeekday;this.repeatUntil=repeatUntil;this.category=category;}
 public void patch(String title,EventKind kind,Instant startsAt,Instant endsAt,Weekday repeatWeekday,LocalDate repeatUntil,Category category,boolean categoryProvided){if(title!=null)this.title=title;if(kind!=null)this.kind=kind;if(startsAt!=null)this.startsAt=startsAt;if(endsAt!=null)this.endsAt=endsAt;if(repeatWeekday!=null)this.repeatWeekday=repeatWeekday;if(repeatUntil!=null)this.repeatUntil=repeatUntil;if(categoryProvided)this.category=category;}

}
