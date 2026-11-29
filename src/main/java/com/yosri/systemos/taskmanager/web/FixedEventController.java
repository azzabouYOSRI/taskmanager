package com.systemos.web;
import com.systemos.domain.FixedEvent;
import com.systemos.service.CatalogService;
import com.systemos.web.dto.FixedEventRequest;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.List;
@RestController @RequestMapping("/api/fixed-events")
public class FixedEventController {
 private final CatalogService service; public FixedEventController(CatalogService service){this.service=service;}
 @GetMapping public List<FixedEvent> list(@RequestParam Instant from,@RequestParam Instant to){return service.fixedEvents(from,to);}
 @PutMapping("/{id}") public FixedEvent put(@PathVariable String id,@RequestBody FixedEventRequest req){return service.putFixedEvent(id,req);}
 @PatchMapping("/{id}") public FixedEvent patch(@PathVariable String id,@RequestBody FixedEventRequest req){return service.patchFixedEvent(id,req);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable String id){service.deleteFixedEvent(id);}
}
