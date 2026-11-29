package com.systemos.repository;

import com.systemos.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface DayCheckinRepository extends JpaRepository<DayCheckin,java.time.LocalDate> { java.util.List<DayCheckin> findAllByDeletedFalseOrderByDayDesc(); java.util.List<DayCheckin> findAllByRevGreaterThanOrderByRevAsc(long rev); }
