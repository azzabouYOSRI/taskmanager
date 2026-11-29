package com.systemos.repository;

import com.systemos.domain.SupportItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SupportItemRepository extends JpaRepository<SupportItem, String> {
    List<SupportItem> findAllByDeletedFalseOrderByUpdatedAtDesc();
    List<SupportItem> findAllByRevGreaterThanOrderByRevAsc(long rev);
}
