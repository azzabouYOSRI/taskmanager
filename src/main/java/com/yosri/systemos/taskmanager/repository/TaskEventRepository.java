package com.systemos.repository;
import com.systemos.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.*;
public interface TaskEventRepository extends JpaRepository<TaskEvent,String> {
 List<TaskEvent> findAllByTask_IdOrderByAtAsc(String taskId);
 List<TaskEvent> findAllByLogicalDayOrderByAtAsc(LocalDate day);
 List<TaskEvent> findAllByRevGreaterThanOrderByRevAsc(long rev);
 long countByTypeAndOutcomeIn(com.systemos.domain.EventType type, java.util.Collection<com.systemos.domain.Outcome> outcomes);
 long countByTypeAndOutcomeInAndLogicalDay(com.systemos.domain.EventType type, java.util.Collection<com.systemos.domain.Outcome> outcomes, LocalDate logicalDay);
}
