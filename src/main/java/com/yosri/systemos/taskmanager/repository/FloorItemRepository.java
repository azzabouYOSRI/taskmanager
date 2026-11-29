package com.systemos.repository;

import com.systemos.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface FloorItemRepository extends JpaRepository<FloorItem,String> {
 List<FloorItem> findAllByDeletedFalseOrderBySortOrderAsc(); List<FloorItem> findAllByRevGreaterThanOrderByRevAsc(long rev); }
