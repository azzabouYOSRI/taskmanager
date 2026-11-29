package com.systemos.web;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import java.util.*;
import java.util.stream.Collectors;
@RestControllerAdvice
public class ApiExceptionHandler {
 @ExceptionHandler(MethodArgumentNotValidException.class)
 public ResponseEntity<Map<String,Object>> invalidFields(MethodArgumentNotValidException ex){Map<String,String> errors=ex.getBindingResult().getFieldErrors().stream().collect(Collectors.toMap(e->e.getField(),e->e.getDefaultMessage()==null?"invalid value":e.getDefaultMessage(),(a,b)->a,LinkedHashMap::new));return ResponseEntity.unprocessableEntity().body(Map.of("status",422,"errors",errors));}
 @ExceptionHandler(HttpMessageNotReadableException.class)
 public ResponseEntity<Map<String,Object>> invalidBody(HttpMessageNotReadableException ex){return ResponseEntity.unprocessableEntity().body(Map.of("status",422,"errors",Map.of("request","Malformed body or invalid enum/date value")));}
 @ExceptionHandler(TodayCapExceededException.class)
 public ResponseEntity<Map<String,Object>> todayCap(TodayCapExceededException ex){return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("status",409,"todayCapWarning",true,"overrideRequired",true,"message",ex.getMessage()));}
}
