package com.marketplace.catalog.controller;

import com.marketplace.catalog.dto.CreateProductRequest;
import com.marketplace.catalog.dto.ProductDto;
import com.marketplace.catalog.dto.UpdateProductRequest;
import com.marketplace.catalog.entity.Product;
import com.marketplace.catalog.service.ProductService;
import com.marketplace.common.dto.ApiResponse;
import com.marketplace.common.dto.PageResponse;
import com.marketplace.common.security.JwtUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Tag(name = "Product API", description = "Endpoints for product catalog management")
public class ProductController {

    private final ProductService productService;

    // ==================== Public read endpoints ====================

    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID", description = "Retrieves detailed product information including variants and stock")
    public ResponseEntity<ProductDto> getProductById(@PathVariable UUID id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    @GetMapping
    @Operation(summary = "Search products",
            description = "Public catalog search. Defaults to active, publicly-visible products; "
                    + "optional filters: free-text query, store, category, brand, price range and status.")
    public ResponseEntity<ApiResponse<PageResponse<ProductDto>>> searchProducts(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) UUID storeId,
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) UUID brandId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Product.ProductStatus status,
            @PageableDefault(size = 20, sort = "createdAt", direction = org.springframework.data.domain.Sort.Direction.DESC)
            Pageable pageable) {
        var page = productService.search(q, storeId, categoryId, brandId, minPrice, maxPrice, status, pageable);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.of(page)));
    }

    @GetMapping("/by-store/{storeId}")
    @Operation(summary = "List a store's public catalog", description = "Active, sellable products of one store")
    public ResponseEntity<ApiResponse<PageResponse<ProductDto>>> listByStore(
            @PathVariable UUID storeId,
            @PageableDefault(size = 20) Pageable pageable) {
        var page = productService.listByStore(storeId, pageable);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.of(page)));
    }

    // ==================== Seller endpoints ====================

    @PostMapping
    @PreAuthorize("hasAnyRole('SELLER','ADMIN','SUPER_ADMIN')")
    @Operation(summary = "Publish a product",
            description = "Creates a product in the caller's own store (owner or active staff). "
                    + "Status DRAFT is the default; send ACTIVE to publish immediately.")
    public ResponseEntity<ApiResponse<ProductDto>> createProduct(
            @Valid @RequestBody CreateProductRequest request,
            @AuthenticationPrincipal JwtUserDetails user) {
        ProductDto created = productService.createProduct(request, user);
        return ResponseEntity.status(201).body(ApiResponse.success(created, "Product created"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SELLER','ADMIN','SUPER_ADMIN')")
    @Operation(summary = "Update a product",
            description = "Partial update; only non-null fields change. Variants and images are replaced "
                    + "wholesale when supplied.")
    public ResponseEntity<ApiResponse<ProductDto>> updateProduct(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateProductRequest request,
            @AuthenticationPrincipal JwtUserDetails user) {
        ProductDto updated = productService.updateProduct(id, request, user);
        return ResponseEntity.ok(ApiResponse.success(updated, "Product updated"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SELLER','ADMIN','SUPER_ADMIN')")
    @Operation(summary = "Archive a product",
            description = "Soft-remove: sets status ARCHIVED and hides the product. Order history that "
                    + "references it stays intact; a hard delete would orphan past order lines.")
    public ResponseEntity<ApiResponse<ProductDto>> archiveProduct(
            @PathVariable UUID id,
            @AuthenticationPrincipal JwtUserDetails user) {
        ProductDto archived = productService.archiveProduct(id, user);
        return ResponseEntity.ok(ApiResponse.success(archived, "Product archived"));
    }

    @GetMapping("/seller")
    @PreAuthorize("hasAnyRole('SELLER','ADMIN','SUPER_ADMIN')")
    @Operation(summary = "List the caller's products",
            description = "Seller console: every product (any status/visibility) of the stores the "
                    + "caller owns or staffs, resolved against store-service.")
    public ResponseEntity<ApiResponse<PageResponse<ProductDto>>> myProducts(
            @PageableDefault(size = 20) Pageable pageable,
            @AuthenticationPrincipal JwtUserDetails user) {
        var page = productService.sellerProducts(user, pageable);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.of(page)));
    }
}
