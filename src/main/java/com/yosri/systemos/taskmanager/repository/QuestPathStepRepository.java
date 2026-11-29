package com.systemos.repository;

import com.systemos.domain.QuestPathStep;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface QuestPathStepRepository extends JpaRepository<QuestPathStep, String> {
    List<QuestPathStep> findAllByPathIdAndDeletedFalseOrderBySortOrderAscUpdatedAtAsc(String pathId);
    List<QuestPathStep> findAllByPathIdOrderBySortOrderAscUpdatedAtAsc(String pathId);
    List<QuestPathStep> findAllByRevGreaterThanOrderByRevAsc(long rev);
}
