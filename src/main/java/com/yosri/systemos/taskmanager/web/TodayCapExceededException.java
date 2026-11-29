package com.systemos.web;
public class TodayCapExceededException extends RuntimeException { public TodayCapExceededException(){super("Today cap exceeded; confirm the override to add this task");} }
