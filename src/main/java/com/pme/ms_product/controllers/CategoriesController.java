package com.pme.ms_product.controllers;

import com.pme.ms_product.DTO.CategoryResponse;
import com.pme.ms_product.entities.Category;
import com.pme.ms_product.entities.Product;
import com.pme.ms_product.services.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoriesController {

    private final CategoryService categoryService;

    @PostMapping
    public ResponseEntity<Category> createCategory(@RequestBody Category cat) {
        Category category = categoryService.createCategorie(cat);
        return ResponseEntity.status(HttpStatus.CREATED).body(category);
    }

    @GetMapping
    public ResponseEntity <List<CategoryResponse>> getAllCategories() {
        List<Category> categoryList = categoryService.getallCategories();
        List<CategoryResponse> responseList = categoryList.stream()
                .map(this::convertToCategoryResponse)
                .toList();
        return ResponseEntity.ok(responseList);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse> getCategoryById(@PathVariable Long id) {
        Category category = categoryService.getCategoriesbyId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, String.format("Category non trouvée avec l'id :"+ id)));
        CategoryResponse categoryResponse = convertToCategoryResponse(category);
        return ResponseEntity.ok(categoryResponse);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        Category category = categoryService.getCategoriesbyId(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, String.format("Category non trouvée avec l'id :"+ id)));
        categoryService.deleteCategory(category);
        return ResponseEntity.noContent().build();
    }

    @PutMapping
    public ResponseEntity<Category> updateCategory(@RequestBody Category cat) {
        Category category = categoryService.updateCategory(cat);
        return ResponseEntity.status(HttpStatus.OK).body(category);
    }

    private CategoryResponse convertToCategoryResponse(Category category) {
        CategoryResponse response = new CategoryResponse();
        response.setId(category.getId());
        response.setName(category.getName());
        response.setDescription(category.getDescription());
        return response;
    }
}
