package com.systemos.repository;

import com.systemos.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface FixedEventRepository extends JpaRepository<FixedEvent,String> { java.util.List<FixedEvent> findAllByDeletedFalse(); java.util.List<FixedEvent> findAllByRevGreaterThanOrderByRevAsc(long rev); }
