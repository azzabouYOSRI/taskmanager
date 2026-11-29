package com.systemos.web;
import com.systemos.domain.AppSetting;
import com.systemos.service.CatalogService;
import com.systemos.web.dto.SettingRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
@RestController @RequestMapping("/api/settings")
public class SettingsController {
 private final CatalogService service; public SettingsController(CatalogService service){this.service=service;}
 @GetMapping public List<AppSetting> list(){return service.settings();}
 @GetMapping("/today-cap") public Map<String,Integer> todayCap(){return Map.of("todayCap",service.todayCap());}
 @PutMapping("/{key}") public AppSetting put(@PathVariable String key,@Valid @RequestBody SettingRequest req){return service.putSetting(key,req);}
}
