package com.systemos.service;

import com.systemos.domain.SyncCounter;
import com.systemos.repository.SyncCounterRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SyncRevisionService {
 private final SyncCounterRepository counters;
 public SyncRevisionService(SyncCounterRepository counters) { this.counters=counters; }
 @Transactional
 public long nextRev() {
  SyncCounter counter=counters.lockCounter().orElseThrow(() -> new IllegalStateException("SyncCounter row id=1 must be initialized before writes"));
  long next=counter.getLastRev()+1; counter.setLastRev(next); return next;
 }
}
