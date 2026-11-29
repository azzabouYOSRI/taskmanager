package com.systemos.repository;
import com.systemos.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.*;
public interface TaskRepository extends JpaRepository<Task,String> {
 Optional<Task> findByIdAndDeletedFalse(String id);
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select t from Task t where t.id = :id and t.deleted = false") Optional<Task> lockActiveById(String id);
 List<Task> findAllByDeletedFalse();
 List<Task> findAllByRevGreaterThanOrderByRevAsc(long rev);
 long countByTodayDateAndStateAndDeletedFalse(LocalDate day, TaskState state);
 List<Task> findAllByCategory_Id(String categoryId);
}
