package com.systemos.repository;

import com.systemos.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface FloorLogRepository extends JpaRepository<FloorLog,FloorLogId> { java.util.List<FloorLog> findAllById_DayBetweenAndDeletedFalseOrderById_DayAsc(java.time.LocalDate from,java.time.LocalDate to); java.util.List<FloorLog> findAllById_DayAndDeletedFalse(java.time.LocalDate day); java.util.List<FloorLog> findAllByRevGreaterThanOrderByRevAsc(long rev); long countById_DayBetween(java.time.LocalDate from, java.time.LocalDate to); long countById_Day(java.time.LocalDate day); }
