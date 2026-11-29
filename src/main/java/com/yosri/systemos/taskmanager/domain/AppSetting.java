package com.systemos.domain;

import jakarta.persistence.*;
@Entity @Table(name="app_setting", indexes=@Index(name="idx_app_setting_rev", columnList="rev"))
public class AppSetting {
 @Id @Column(name="key", nullable=false) private String key;
 @Column(name="value", nullable=false) private String value;
 @Column(name="updated_at", nullable=false) private java.time.Instant updatedAt;
 @Column(nullable=false) private long rev;
 protected AppSetting() {}
 public String getValue() { return value; }
 public String getKey(){return key;}
 public long getRev(){return rev;}
 public void upsertValue(String value,java.time.Instant updatedAt,long rev){this.value=value;this.updatedAt=updatedAt;this.rev=rev;}
 public AppSetting(String key,String value,java.time.Instant updatedAt,long rev){this.key=key;this.value=value;this.updatedAt=updatedAt;this.rev=rev;}
 public java.time.Instant getUpdatedAt(){return updatedAt;}
}
