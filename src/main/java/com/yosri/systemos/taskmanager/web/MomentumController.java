package com.systemos.web;

import com.systemos.domain.EventType;
import com.systemos.domain.Outcome;
import com.systemos.repository.TaskEventRepository;
import com.systemos.repository.CalmSpaceEntryRepository;
import com.systemos.repository.FloorLogRepository;
import com.systemos.service.LogicalDayService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/momentum")
public class MomentumController {
    private static final List<Outcome> EFFORT_OUTCOMES = List.of(
            Outcome.DONE_EASY, Outcome.DONE, Outcome.DONE_HARD, Outcome.PARTIAL);

    private final TaskEventRepository events;
    private final LogicalDayService logicalDay;
    private final CalmSpaceEntryRepository calmSpaceEntries;
    private final FloorLogRepository floorLogs;

    public MomentumController(TaskEventRepository events, LogicalDayService logicalDay, CalmSpaceEntryRepository calmSpaceEntries, FloorLogRepository floorLogs) {
        this.events = events;
        this.logicalDay = logicalDay;
        this.calmSpaceEntries = calmSpaceEntries;
        this.floorLogs = floorLogs;
    }

    @GetMapping
    public Map<String, Long> getMomentum() {
        long totalEffort = events.countByTypeAndOutcomeIn(EventType.OUTCOME, EFFORT_OUTCOMES) + calmSpaceEntries.countByDeletedFalse() + floorLogs.countById_DayBetween(java.time.LocalDate.of(1970, 1, 1), java.time.LocalDate.of(9999, 12, 31));
        long effortToday = events.countByTypeAndOutcomeInAndLogicalDay(EventType.OUTCOME, EFFORT_OUTCOMES, logicalDay.today()) + calmSpaceEntries.countByDayAndDeletedFalse(logicalDay.today()) + floorLogs.countById_Day(logicalDay.today());
        return Map.of("totalEffort", totalEffort, "effortToday", effortToday);
    }
}
