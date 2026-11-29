package com.systemos.service;

import com.systemos.domain.*;
import com.systemos.repository.*;
import com.systemos.web.dto.FloorLogResponse;
import com.systemos.web.dto.TaskEventResponse;
import com.systemos.web.dto.TaskResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Read-only revision feed for clients that need to catch up with persisted changes. */
@Service
public class SyncService {
    private final SyncCounterRepository counters;
    private final CategoryRepository categories;
    private final TaskRepository tasks;
    private final TaskEventRepository taskEvents;
    private final FloorItemRepository floorItems;
    private final FloorLogRepository floorLogs;
    private final DayCheckinRepository checkins;
    private final AppSettingRepository settings;
    private final WeeklyReviewRepository reviews;
    private final FixedEventRepository fixedEvents;
    private final TaskTemplateRepository templates;
    private final CalmSpaceEntryRepository calmSpaceEntries;
    private final SupportItemRepository supportItems;
    private final SupportPlanRepository supportPlans;
    private final QuestPathRepository questPaths;
    private final QuestPathStepRepository questPathSteps;

    public SyncService(SyncCounterRepository counters, CategoryRepository categories, TaskRepository tasks,
                       TaskEventRepository taskEvents, FloorItemRepository floorItems, FloorLogRepository floorLogs,
                       DayCheckinRepository checkins, AppSettingRepository settings, WeeklyReviewRepository reviews,
                       FixedEventRepository fixedEvents, TaskTemplateRepository templates,
                       CalmSpaceEntryRepository calmSpaceEntries, SupportItemRepository supportItems, SupportPlanRepository supportPlans,
                       QuestPathRepository questPaths, QuestPathStepRepository questPathSteps) {
        this.counters = counters;
        this.categories = categories;
        this.tasks = tasks;
        this.taskEvents = taskEvents;
        this.floorItems = floorItems;
        this.floorLogs = floorLogs;
        this.checkins = checkins;
        this.settings = settings;
        this.reviews = reviews;
        this.fixedEvents = fixedEvents;
        this.templates = templates;
        this.calmSpaceEntries = calmSpaceEntries;
        this.supportItems = supportItems;
        this.supportPlans = supportPlans;
        this.questPaths = questPaths;
        this.questPathSteps = questPathSteps;
    }

    @Transactional(readOnly = true)
    public SyncResponse changes(long since, int requestedLimit) {
        if (since < 0) throw new IllegalArgumentException("since must be non-negative");
        int limit = Math.max(1, Math.min(requestedLimit, 5000));
        List<SyncChange> changes = new ArrayList<>();

        categories.findAllByRevGreaterThanOrderByRevAsc(since).forEach(x -> add(changes, "CATEGORY", x.getId(), x.getRev(), x.getUpdatedAt(), x.isDeleted(), new CategoryData(x.getName(), x.getColor(), x.getSortOrder(), x.isArchived())));
        tasks.findAllByRevGreaterThanOrderByRevAsc(since).forEach(x -> add(changes, "TASK", x.getId(), x.getRev(), x.getUpdatedAt(), x.isDeleted(), TaskResponse.from(x)));
        taskEvents.findAllByRevGreaterThanOrderByRevAsc(since).forEach(x -> add(changes, "TASK_EVENT", x.getId(), x.getRev(), x.getAt(), false, TaskEventResponse.from(x)));
        floorItems.findAllByRevGreaterThanOrderByRevAsc(since).forEach(x -> add(changes, "FLOOR_ITEM", x.getId(), x.getRev(), x.getUpdatedAt(), x.isDeleted(), new FloorItemData(x.getTitle(), x.getSortOrder(), x.isActive())));
        floorLogs.findAllByRevGreaterThanOrderByRevAsc(since).forEach(x -> add(changes, "FLOOR_LOG", x.getId().getFloorItemId() + ":" + x.getId().getDay(), x.getRev(), x.getUpdatedAt(), x.isDeleted(), FloorLogResponse.from(x)));
        checkins.findAllByRevGreaterThanOrderByRevAsc(since).forEach(x -> add(changes, "DAY_CHECKIN", x.getDay().toString(), x.getRev(), x.getUpdatedAt(), x.isDeleted(), new CheckinData(x.getEnergy(), x.isNightOut(), x.getWin())));
        settings.findAllByRevGreaterThanOrderByRevAsc(since).forEach(x -> add(changes, "APP_SETTING", x.getKey(), x.getRev(), x.getUpdatedAt(), false, new SettingData(x.getValue())));
        reviews.findAllByRevGreaterThanOrderByRevAsc(since).forEach(x -> add(changes, "WEEKLY_REVIEW", x.getWeekOf().toString(), x.getRev(), x.getUpdatedAt(), x.isDeleted(), new ReviewData(x.getFocus(), x.getWin1(), x.getWin2(), x.getWin3(), x.getChallenge(), x.getLearned(), x.getOverall())));
        fixedEvents.findAllByRevGreaterThanOrderByRevAsc(since).forEach(x -> add(changes, "FIXED_EVENT", x.getId(), x.getRev(), x.getUpdatedAt(), x.isDeleted(), new FixedEventData(x.getTitle(), x.getKind(), x.getStartsAt(), x.getEndsAt(), x.getRepeatWeekday(), x.getRepeatUntil(), x.getCategoryId())));
        templates.findAllByRevGreaterThanOrderByRevAsc(since).forEach(x -> add(changes, "TASK_TEMPLATE", x.getId(), x.getRev(), x.getUpdatedAt(), x.isDeleted(), new TemplateData(x.getName(), x.getCategoryId(), x.getSize(), x.getEnergy(), x.getCommitment(), x.getPlace(), x.getNotes(), x.getCreatedAt())));
        calmSpaceEntries.findAllByRevGreaterThanOrderByRevAsc(since).forEach(x -> add(changes, "CALM_SPACE_ENTRY", x.getDay().toString(), x.getRev(), x.getUpdatedAt(), x.isDeleted(), new CalmSpaceData(x.getMood(), x.getMorningAnchor(), x.getEveningRelease(), x.getTriggerMoment(), x.getPhysicalSensation(), x.getReframedThought(), x.getCopingTools(), x.getAffirmation(), x.getKindToSelf(), x.getReachedOut())));
        supportItems.findAllByRevGreaterThanOrderByRevAsc(since).forEach(x -> add(changes, "SUPPORT_ITEM", x.getId(), x.getRev(), x.getUpdatedAt(), x.isDeleted(), new SupportItemData(x.getTitle(), x.getNote(), x.getKind(), x.isActive())));
        supportPlans.findAllByRevGreaterThanOrderByRevAsc(since).forEach(x -> add(changes, "SUPPORT_PLAN", x.getId(), x.getRev(), x.getUpdatedAt(), x.isDeleted(), new SupportPlanData(x.getTaskId(), x.getCue(), x.getTryResponse(), x.getFallbackResponse(), x.isActive())));
        questPaths.findAllByRevGreaterThanOrderByRevAsc(since).forEach(x -> add(changes, "QUEST_PATH", x.getId(), x.getRev(), x.getUpdatedAt(), x.isDeleted(), new QuestPathData(x.getTitle(), x.getDescription(), x.isActive())));
        questPathSteps.findAllByRevGreaterThanOrderByRevAsc(since).forEach(x -> add(changes, "QUEST_PATH_STEP", x.getId(), x.getRev(), x.getUpdatedAt(), x.isDeleted(), new QuestPathStepData(x.getPathId(), x.getTaskId(), x.getTitle(), x.getSortOrder())));

        changes.sort(Comparator.comparingLong(SyncChange::rev));
        long highWater = counters.findById(1).map(SyncCounter::getLastRev).orElse(0L);
        boolean resetRequired = since > highWater;
        boolean hasMore = changes.size() > limit;
        List<SyncChange> page = hasMore ? List.copyOf(changes.subList(0, limit)) : List.copyOf(changes);
        long nextSince = resetRequired ? 0 : hasMore ? page.get(page.size() - 1).rev() : highWater;
        return new SyncResponse(since, nextSince, highWater, hasMore, resetRequired, page);
    }

    private void add(List<SyncChange> into, String type, String id, long rev, Instant updatedAt, boolean deleted, Object data) {
        into.add(new SyncChange(type, id, rev, updatedAt, deleted, data));
    }

    public record SyncChange(String entityType, String id, long rev, Instant updatedAt, boolean deleted, Object data) {}
    public record SyncResponse(long since, long nextSince, long latestRev, boolean hasMore, boolean resetRequired, List<SyncChange> changes) {}
    public record CategoryData(String name, String color, int sortOrder, boolean archived) {}
    public record FloorItemData(String title, int sortOrder, boolean active) {}
    public record CheckinData(CheckinEnergy energy, boolean nightOut, String win) {}
    public record SettingData(String value) {}
    public record ReviewData(String focus, String win1, String win2, String win3, String challenge, String learned, Integer overall) {}
    public record FixedEventData(String title, EventKind kind, Instant startsAt, Instant endsAt, Weekday repeatWeekday, java.time.LocalDate repeatUntil, String categoryId) {}
    public record TemplateData(String name, String categoryId, Size size, Energy energy, Commitment commitment, String place, String notes, Instant createdAt) {}
    public record CalmSpaceData(CalmMood mood, String morningAnchor, String eveningRelease, String triggerMoment,
                                String physicalSensation, String reframedThought, String copingTools,
                                String affirmation, Boolean kindToSelf, Boolean reachedOut) {}
    public record SupportItemData(String title, String note, SupportKind kind, boolean active) {}
    public record SupportPlanData(String taskId, String cue, String tryResponse, String fallbackResponse, boolean active) {}
    public record QuestPathData(String title, String description, boolean active) {}
    public record QuestPathStepData(String pathId, String taskId, String title, int sortOrder) {}
}
