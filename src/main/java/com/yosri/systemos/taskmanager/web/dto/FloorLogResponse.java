package com.systemos.web.dto;
import com.systemos.domain.FloorLog;
import java.time.LocalDate;
public record FloorLogResponse(String floorItemId,LocalDate day,String mark,long rev,boolean deleted){public static FloorLogResponse from(FloorLog x){return new FloorLogResponse(x.getId().getFloorItemId(),x.getId().getDay(),x.getMark().name(),x.getRev(),x.isDeleted());}}
