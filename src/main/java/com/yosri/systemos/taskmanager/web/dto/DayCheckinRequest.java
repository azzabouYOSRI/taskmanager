package com.systemos.web.dto;
import com.systemos.domain.CheckinEnergy;
public record DayCheckinRequest(CheckinEnergy energy,Boolean nightOut,String win){}
