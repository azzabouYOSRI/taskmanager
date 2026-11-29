package com.systemos.web;
import com.systemos.domain.Category;
import com.systemos.service.CatalogService;
import com.systemos.web.dto.CategoryRequest;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/categories")
public class CategoryController {
 private final CatalogService service; public CategoryController(CatalogService service){this.service=service;}
 @GetMapping public List<Category> list(){return service.categories();}
 @PutMapping("/{id}") public Category put(@PathVariable String id,@Valid @RequestBody CategoryRequest req){return service.putCategory(id,req);}
 @PatchMapping("/{id}") public Category patch(@PathVariable String id,@RequestBody CategoryRequest req){return service.patchCategory(id,req);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable String id){service.deleteCategory(id);}
}
