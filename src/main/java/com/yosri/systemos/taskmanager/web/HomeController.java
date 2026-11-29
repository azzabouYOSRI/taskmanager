package com.systemos.web;
import com.systemos.domain.*;
import com.systemos.repository.*;
import com.systemos.service.*;
import com.systemos.web.dto.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
@RestController
public class HomeController {
 private final TaskService tasks; private final DailyRecordService daily; private final FloorItemRepository items; private final LogicalDayService logicalDay;
 public HomeController(TaskService tasks,DailyRecordService daily,FloorItemRepository items,LogicalDayService logicalDay){this.tasks=tasks;this.daily=daily;this.items=items;this.logicalDay=logicalDay;}
 @GetMapping("/api/today") public TodayResponse today(){LocalDate day=logicalDay.today();List<TaskResponse> ts=tasks.list(null,null,day,null);return new TodayResponse(day,ts,items.findAllByDeletedFalseOrderBySortOrderAsc(),daily.logs(day,null,null),daily.getCheckin(day));}
 @GetMapping("/api/inbox") public InboxResponse inbox(){List<TaskResponse> items=tasks.inbox();return new InboxResponse(items.size(),items);}
 public record TodayResponse(LocalDate day,List<TaskResponse> tasks,List<FloorItem> floorItems,List<FloorLogResponse> floorLogs,DayCheckin checkin){}
 public record InboxResponse(int count,List<TaskResponse> tasks){}
}
