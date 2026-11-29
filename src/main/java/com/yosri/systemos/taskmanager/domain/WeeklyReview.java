package com.systemos.domain;

import jakarta.persistence.*;
import java.time.LocalDate;
@Entity @Table(name="weekly_review", indexes=@Index(name="idx_weekly_review_rev", columnList="rev"))
public class WeeklyReview extends SyncedEntity {
 @Id @Column(name="week_of", nullable=false) private LocalDate weekOf;
 private String focus;
 @Column(name="win_1") private String win1;
 @Column(name="win_2") private String win2;
 @Column(name="win_3") private String win3;
 private String challenge;
 private String learned;
 @Column(name="overall") private Integer overall;
 protected WeeklyReview() {}

 public WeeklyReview(LocalDate weekOf){this.weekOf=weekOf;}
 public LocalDate getWeekOf(){return weekOf;} public String getFocus(){return focus;} public String getWin1(){return win1;} public String getWin2(){return win2;} public String getWin3(){return win3;} public String getChallenge(){return challenge;} public String getLearned(){return learned;} public Integer getOverall(){return overall;}
 public void upsert(String focus,String win1,String win2,String win3,String challenge,String learned,Integer overall){this.focus=focus;this.win1=win1;this.win2=win2;this.win3=win3;this.challenge=challenge;this.learned=learned;this.overall=overall;}

}
