package com.systemos.repository;

import com.systemos.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface WeeklyReviewRepository extends JpaRepository<WeeklyReview,java.time.LocalDate> { java.util.List<WeeklyReview> findAllByDeletedFalseOrderByWeekOfDesc(); java.util.List<WeeklyReview> findAllByRevGreaterThanOrderByRevAsc(long rev); }
