package com.systemos.service;

import com.systemos.domain.*;
import com.systemos.repository.*;
import com.systemos.web.dto.*;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.*;
import java.util.*;

@Service
public class DailyRecordService {
 private final FloorLogRepository logs; private final FloorItemRepository items; private final DayCheckinRepository checkins; private final WeeklyReviewRepository reviews; private final FixedEventRepository fixedEvents; private final SyncRevisionService revs; private final ZoneId zone;
 public DailyRecordService(FloorLogRepository logs,FloorItemRepository items,DayCheckinRepository checkins,WeeklyReviewRepository reviews,FixedEventRepository fixedEvents,SyncRevisionService revs,@org.springframework.beans.factory.annotation.Value("${systemos.time-zone:Europe/Rome}") String zone){this.logs=logs;this.items=items;this.checkins=checkins;this.reviews=reviews;this.fixedEvents=fixedEvents;this.revs=revs;this.zone=ZoneId.of(zone);}
 @Transactional public FloorLogResponse setMark(String itemId,LocalDate day,FloorMark mark){FloorItem item=items.findById(itemId).filter(x->!x.isDeleted()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Floor item not found"));FloorLogId id=new FloorLogId(itemId,day);FloorLog log=logs.findById(id).orElse(null);Instant now=Instant.now();if(log==null){log=new FloorLog(id,item,mark);log.setSync(now,revs.nextRev());}else{log.setMark(mark);log.restore(now,revs.nextRev());}return FloorLogResponse.from(logs.save(log));}
 @Transactional(readOnly=true) public List<FloorLogResponse> logs(LocalDate day,LocalDate from,LocalDate to){if(day==null&&from.isAfter(to))throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,"from must be on or before to");List<FloorLog> found=day!=null?logs.findAllById_DayAndDeletedFalse(day):logs.findAllById_DayBetweenAndDeletedFalseOrderById_DayAsc(from,to);return found.stream().map(FloorLogResponse::from).toList();}
 @Transactional public void untick(String itemId,LocalDate day){FloorLog log=logs.findById(new FloorLogId(itemId,day)).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Floor log not found"));if(!log.isDeleted())log.markDeleted(Instant.now(),revs.nextRev());logs.save(log);}
 @Transactional public DayCheckin putCheckin(LocalDate day,DayCheckinRequest req){DayCheckin c=checkins.findById(day).orElse(null);Instant now=Instant.now();if(c==null){c=new DayCheckin(day,req.energy(),req.nightOut()==null?nightOutFor(day):req.nightOut(),req.win());c.setSync(now,revs.nextRev());}else{c.upsert(req.energy(),req.nightOut(),req.win());c.restore(now,revs.nextRev());}return checkins.save(c);}
 @Transactional(readOnly=true) public DayCheckin getCheckin(LocalDate day){return checkins.findById(day).filter(x->!x.isDeleted()).orElse(null);}
 @Transactional public void deleteCheckin(LocalDate day){DayCheckin c=checkins.findById(day).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Check-in not found"));c.markDeleted(Instant.now(),revs.nextRev());checkins.save(c);}
 @Transactional public WeeklyReview putReview(LocalDate weekOf,WeeklyReviewRequest req){if(weekOf.getDayOfWeek()!=DayOfWeek.MONDAY)throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,"weekOf must be a Monday");WeeklyReview r=reviews.findById(weekOf).orElse(null);Instant now=Instant.now();if(r==null){r=new WeeklyReview(weekOf);r.upsert(req.focus(),req.win1(),req.win2(),req.win3(),req.challenge(),req.learned(),req.overall());r.setSync(now,revs.nextRev());}else{r.upsert(req.focus(),req.win1(),req.win2(),req.win3(),req.challenge(),req.learned(),req.overall());r.restore(now,revs.nextRev());}return reviews.save(r);}
 @Transactional(readOnly=true) public WeeklyReview getReview(LocalDate weekOf){return reviews.findById(weekOf).filter(x->!x.isDeleted()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Weekly review not found"));}
 @Transactional(readOnly=true) public List<WeeklyReview> reviews(){return reviews.findAllByDeletedFalseOrderByWeekOfDesc();}
 @Transactional public void deleteReview(LocalDate weekOf){WeeklyReview r=getReview(weekOf);r.markDeleted(Instant.now(),revs.nextRev());reviews.save(r);}
 private boolean nightOutFor(LocalDate day){return fixedEvents.findAllByDeletedFalse().stream().filter(e->e.getKind()==EventKind.NIGHT_OUT).anyMatch(e->{LocalDate start=e.getStartsAt().atZone(zone).toLocalDate();if(e.getRepeatWeekday()==null)return start.equals(day);return !day.isBefore(start)&&(e.getRepeatUntil()==null||!day.isAfter(e.getRepeatUntil()))&&e.getRepeatWeekday().name().equals(day.getDayOfWeek().name().substring(0,3));});}
}
