package com.shopstream.productservice.controller;

import com.shopstream.productservice.docs.BadRequestResponse;
import com.shopstream.productservice.docs.ConflictResponse;
import com.shopstream.productservice.docs.NotFoundResponse;
import com.shopstream.productservice.dto.CreateCategoryRequest;
import com.shopstream.productservice.dto.CategoryResponse;
import com.shopstream.productservice.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Categories", description = "Product categories")
@RestController
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @Operation(summary = "List all categories")
    @ApiResponse(responseCode = "200", description = "All categories")
    @GetMapping
    public List<CategoryResponse> getCategories() {
        return categoryService.getAllCategories();
    }

    @Operation(summary = "Create a category")
    @ApiResponse(responseCode = "201", description = "Category created")
    @BadRequestResponse(description = "Validation failed or malformed JSON")
    @ConflictResponse(description = "Category name already exists")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse createCategory(@Valid @RequestBody CreateCategoryRequest request) {        return categoryService.createCategory(request);
    }

    @Operation(summary = "Delete a category")
    @ApiResponse(responseCode = "204", description = "Category deleted")
    @NotFoundResponse(description = "Category not found")
    @ConflictResponse(description = "Category is still used by products")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
    }
}
