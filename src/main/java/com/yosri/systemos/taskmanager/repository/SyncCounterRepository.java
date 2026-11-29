package com.systemos.repository;

import com.systemos.domain.*;
import org.springframework.data.jpa.repository.*;
import jakarta.persistence.LockModeType;
import java.util.*;
public interface SyncCounterRepository extends JpaRepository<SyncCounter,Integer> { @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select s from SyncCounter s where s.id = 1") Optional<SyncCounter> lockCounter(); }
