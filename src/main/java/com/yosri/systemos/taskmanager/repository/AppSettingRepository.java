package com.systemos.repository;

import com.systemos.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface AppSettingRepository extends JpaRepository<AppSetting,String> { java.util.List<AppSetting> findAllByRevGreaterThanOrderByRevAsc(long rev); }
