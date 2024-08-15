package com.expense.expense_tracker.category;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/category")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService categoryService;

    @PostMapping
    ResponseEntity<?> addCategory(@RequestBody CategoryRequest categoryRequest){
        CategoryResponse categoryResponse = categoryService.addCategory(categoryRequest);
        Map<String, CategoryResponse> response = new HashMap<>();
        response.put("category", categoryResponse);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE,"application/json").body(response);
    }

    @GetMapping
    ResponseEntity<?> getAllCategories(){
        List<CategoryResponse> allCategories= categoryService.getAllCategories();
        Map<String, List<CategoryResponse>> response = new HashMap<>();
        response.put("allCategories", allCategories);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE,"application/json").body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Category deleted successfully");
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, "application/json")
                .body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, CategoryResponse>> editCategory(@PathVariable Long id, @RequestBody CategoryRequest categoryRequest) {
        CategoryResponse updatedCategory = categoryService.editCategory(id, categoryRequest);
        Map<String, CategoryResponse> response = new HashMap<>();
        response.put("category", updatedCategory);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, "application/json")
                .body(response);
    }


}
