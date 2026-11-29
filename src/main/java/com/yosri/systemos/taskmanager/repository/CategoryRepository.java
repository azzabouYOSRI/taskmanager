package com.systemos.repository;

import com.systemos.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface CategoryRepository extends JpaRepository<Category,String> {
 List<Category> findAllByRevGreaterThanOrderByRevAsc(long rev);
 List<Category> findAllByDeletedFalseOrderBySortOrderAsc(); }
