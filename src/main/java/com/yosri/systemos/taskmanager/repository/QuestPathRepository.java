package com.systemos.repository;

import com.systemos.domain.QuestPath;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface QuestPathRepository extends JpaRepository<QuestPath, String> {
    List<QuestPath> findAllByDeletedFalseOrderByUpdatedAtDesc();
    List<QuestPath> findAllByRevGreaterThanOrderByRevAsc(long rev);
}
