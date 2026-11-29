package com.systemos.service;

import com.systemos.domain.SyncCounter;
import com.systemos.repository.SyncCounterRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class SyncCounterInitializer implements ApplicationRunner {
 private final SyncCounterRepository counters;
 public SyncCounterInitializer(SyncCounterRepository counters) { this.counters=counters; }
 @Override @Transactional public void run(ApplicationArguments args) {
  if(!counters.existsById(1)) { SyncCounter row=new SyncCounter(1,0); counters.save(row); }
 }
}
