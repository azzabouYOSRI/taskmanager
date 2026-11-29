package com.systemos.service;

import com.systemos.repository.AppSettingRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.time.*;

/** The single place that maps an instant to the user's logical calendar day. */
@Service
public class LogicalDayService {
 private final AppSettingRepository settings;
 private final ZoneId zone;
 public LogicalDayService(AppSettingRepository settings, @Value("${systemos.time-zone:Europe/Rome}") String zone) { this.settings=settings; this.zone=ZoneId.of(zone); }
 public LocalDate today() {
  LocalTime cutoff=settings.findById("day_cutoff").map(s -> LocalTime.parse(s.getValue())).orElse(LocalTime.of(4,0));
  ZonedDateTime now=ZonedDateTime.now(zone);
  LocalDate date=now.toLocalDate();
  return now.toLocalTime().isBefore(cutoff) ? date.minusDays(1) : date;
 }
}
