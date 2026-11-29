package com.systemos.domain;

import jakarta.persistence.*;
import java.time.LocalDate;
@Entity @Table(name="day_checkin", indexes=@Index(name="idx_day_checkin_rev", columnList="rev"))
public class DayCheckin extends SyncedEntity {
 @Id @Column(name="day", nullable=false) private LocalDate day;
 @Enumerated(EnumType.STRING) private CheckinEnergy energy;
 @Column(name="night_out", nullable=false) private boolean nightOut;
 @Column(columnDefinition="text") private String win;
 protected DayCheckin() {}

 public DayCheckin(LocalDate day,CheckinEnergy energy,boolean nightOut,String win){this.day=day;this.energy=energy;this.nightOut=nightOut;this.win=win;}
 public LocalDate getDay(){return day;} public CheckinEnergy getEnergy(){return energy;} public boolean isNightOut(){return nightOut;} public String getWin(){return win;}
 public void upsert(CheckinEnergy energy,Boolean nightOut,String win){if(energy!=null)this.energy=energy;if(nightOut!=null)this.nightOut=nightOut;if(win!=null)this.win=win;}

}
