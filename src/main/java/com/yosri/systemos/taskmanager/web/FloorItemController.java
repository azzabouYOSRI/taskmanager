package com.systemos.web;
import com.systemos.domain.FloorItem;
import com.systemos.service.CatalogService;
import com.systemos.web.dto.FloorItemRequest;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/floor-items")
public class FloorItemController {
 private final CatalogService service; public FloorItemController(CatalogService service){this.service=service;}
 @GetMapping public List<FloorItem> list(){return service.floorItems();}
 @PutMapping("/{id}") public FloorItem put(@PathVariable String id,@RequestBody FloorItemRequest req){return service.putFloorItem(id,req);}
 @PatchMapping("/{id}") public FloorItem patch(@PathVariable String id,@RequestBody FloorItemRequest req){return service.patchFloorItem(id,req);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable String id){service.deleteFloorItem(id);}
}
