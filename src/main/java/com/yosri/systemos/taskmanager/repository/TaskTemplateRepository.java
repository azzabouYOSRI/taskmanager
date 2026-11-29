package com.systemos.repository;

import com.systemos.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface TaskTemplateRepository extends JpaRepository<TaskTemplate,String> { java.util.List<TaskTemplate> findAllByDeletedFalseOrderByNameAsc(); java.util.List<TaskTemplate> findAllByRevGreaterThanOrderByRevAsc(long rev); }
