package com.systemos.repository;

import com.systemos.domain.CalmSpaceEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface CalmSpaceEntryRepository extends JpaRepository<CalmSpaceEntry, LocalDate> {
    long countByDeletedFalse();
    long countByDayAndDeletedFalse(LocalDate day);
    List<CalmSpaceEntry> findAllByRevGreaterThanOrderByRevAsc(long rev);
}
