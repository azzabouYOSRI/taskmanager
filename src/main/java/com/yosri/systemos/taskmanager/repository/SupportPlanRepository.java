package com.systemos.repository;

import com.systemos.domain.SupportPlan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SupportPlanRepository extends JpaRepository<SupportPlan, String> {
    List<SupportPlan> findAllByDeletedFalseOrderByUpdatedAtDesc();
    List<SupportPlan> findAllByRevGreaterThanOrderByRevAsc(long rev);
}
