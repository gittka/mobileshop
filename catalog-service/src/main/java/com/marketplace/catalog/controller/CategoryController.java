package com.marketplace.catalog.controller;

import com.marketplace.catalog.dto.CategoryDto;
import com.marketplace.catalog.dto.CategoryTreeDto;
import com.marketplace.catalog.service.CategoryService;
import com.marketplace.common.dto.ApiResponse;
import com.marketplace.common.dto.PageResponse;
import com.marketplace.common.security.JwtUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Categories", description = "Category tree and catalogue organisation")
@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @Operation(summary = "Fetch the full active category tree")
    @GetMapping("/tree")
    public ResponseEntity<ApiResponse<List<CategoryTreeDto>>> getCategoryTree() {
        return ResponseEntity.ok(ApiResponse.success(categoryService.getCategoryTree()));
    }

    @Operation(summary = "List active categories (paged)")
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<CategoryDto>>> getAllCategories(
            @PageableDefault(size = 20) PageRequest pageable) {
        return ResponseEntity.ok(ApiResponse.success(categoryService.getAllCategories(pageable)));
    }

    @Operation(summary = "Get a category by id")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryDto>> getCategoryById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(categoryService.getCategoryById(id)));
    }

    @Operation(summary = "Get children of a category")
    @GetMapping("/{id}/children")
    public ResponseEntity<ApiResponse<List<CategoryDto>>> getChildren(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(categoryService.getChildrenCategories(id)));
    }

    @Operation(summary = "Search active categories")
    @GetMapping("/search/{term}")
    public ResponseEntity<ApiResponse<List<CategoryDto>>> search(@PathVariable String term) {
        return ResponseEntity.ok(ApiResponse.success(categoryService.searchCategories(term)));
    }

    @Operation(summary = "Create a category (admin)")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CategoryDto>> createCategory(
            @Valid @RequestBody CategoryDto dto,
            @AuthenticationPrincipal JwtUserDetails userDetails) {
        return ResponseEntity.status(201).body(ApiResponse.success(
                categoryService.createCategory(dto, userDetails.getUserId()), "Category created"));
    }

    @Operation(summary = "Update a category (admin)")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CategoryDto>> updateCategory(
            @PathVariable UUID id,
            @Valid @RequestBody CategoryDto dto,
            @AuthenticationPrincipal JwtUserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.success(
                categoryService.updateCategory(id, dto, userDetails.getUserId()), "Category updated"));
    }

    @Operation(summary = "Toggle a category's active status (admin)")
    @PostMapping("/toggle/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CategoryDto>> toggleActive(
            @PathVariable UUID id,
            @AuthenticationPrincipal JwtUserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.success(
                categoryService.toggleActiveStatus(id, userDetails.getUserId()), "Category status toggled"));
    }

    @Operation(summary = "Delete a category (admin)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteCategory(@PathVariable UUID id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
}
