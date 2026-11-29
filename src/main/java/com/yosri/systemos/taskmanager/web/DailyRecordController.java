package com.systemos.web;
import com.systemos.domain.*;
import com.systemos.service.DailyRecordService;
import com.systemos.web.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
@RestController
public class DailyRecordController {
 private final DailyRecordService service; public DailyRecordController(DailyRecordService service){this.service=service;}
 @PutMapping("/api/floor-logs/{itemId}/{day}") public FloorLogResponse setMark(@PathVariable String itemId,@PathVariable LocalDate day,@Valid @RequestBody FloorLogRequest req){return service.setMark(itemId,day,req.mark());}
 @GetMapping("/api/floor-logs") public List<FloorLogResponse> logs(@RequestParam(required=false) LocalDate day,@RequestParam(required=false) LocalDate from,@RequestParam(required=false) LocalDate to){if(day==null&&(from==null||to==null))throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST,"Provide day or from and to");return service.logs(day,from,to);}
 @DeleteMapping("/api/floor-logs/{itemId}/{day}") @ResponseStatus(HttpStatus.NO_CONTENT) public void untick(@PathVariable String itemId,@PathVariable LocalDate day){service.untick(itemId,day);}
 @PutMapping("/api/checkins/{day}") public DayCheckin putCheckin(@PathVariable LocalDate day,@RequestBody DayCheckinRequest req){return service.putCheckin(day,req);}
 @GetMapping("/api/checkins/{day}") public DayCheckin getCheckin(@PathVariable LocalDate day){DayCheckin c=service.getCheckin(day);if(c==null)throw new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND,"Check-in not found");return c;}
 @DeleteMapping("/api/checkins/{day}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteCheckin(@PathVariable LocalDate day){service.deleteCheckin(day);}
 @GetMapping("/api/reviews") public List<WeeklyReview> reviews(){return service.reviews();}
 @PutMapping("/api/reviews/{weekOf}") public WeeklyReview putReview(@PathVariable LocalDate weekOf,@Valid @RequestBody WeeklyReviewRequest req){return service.putReview(weekOf,req);}
 @GetMapping("/api/reviews/{weekOf}") public WeeklyReview getReview(@PathVariable LocalDate weekOf){return service.getReview(weekOf);}
 @DeleteMapping("/api/reviews/{weekOf}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteReview(@PathVariable LocalDate weekOf){service.deleteReview(weekOf);}
}
