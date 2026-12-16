package com.marketplace.review.controller;

import com.marketplace.common.dto.ApiResponse;
import com.marketplace.common.security.JwtUserDetails;
import com.marketplace.review.dto.CreateReviewRequest;
import com.marketplace.review.dto.ProductReviewStatsDto;
import com.marketplace.review.dto.ReviewDto;
import com.marketplace.review.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Tag(name = "Reviews", description = "Product reviews with proof-of-purchase enforcement")
@RestController
@RequestMapping("/api/v1/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    @Operation(summary = "Create or update a review",
            description = "The customer must hold a delivered order containing the product. " +
                    "One review per (customer, product): republishing replaces the previous one.")
    public ResponseEntity<ApiResponse<ReviewDto>> create(
            @Valid @RequestBody CreateReviewRequest request,
            @AuthenticationPrincipal JwtUserDetails user) {
        return ResponseEntity.ok(ApiResponse.success(reviewService.createReview(user, request)));
    }

    @GetMapping("/product/{productId}")
    @Operation(summary = "List visible reviews for a product")
    public ResponseEntity<ApiResponse<Page<ReviewDto>>> byProduct(
            @PathVariable("productId") UUID productId,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(reviewService.getReviewsForProduct(productId, pageable)));
    }

    @GetMapping("/product/{productId}/stats")
    @Operation(summary = "Aggregate rating stats for a product")
    public ResponseEntity<ApiResponse<ProductReviewStatsDto>> stats(
            @PathVariable("productId") UUID productId) {
        return ResponseEntity.ok(ApiResponse.success(reviewService.getProductStats(productId)));
    }

    @GetMapping("/store/{storeId}")
    @Operation(summary = "List visible reviews for a store")
    public ResponseEntity<ApiResponse<Page<ReviewDto>>> byStore(
            @PathVariable("storeId") UUID storeId,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(reviewService.getReviewsForStore(storeId, pageable)));
    }

    @GetMapping("/store/{storeId}/stats")
    @Operation(summary = "Aggregate rating stats for a store (all its products)")
    public ResponseEntity<ApiResponse<ProductReviewStatsDto>> storeStats(
            @PathVariable("storeId") UUID storeId) {
        return ResponseEntity.ok(ApiResponse.success(reviewService.getStoreStats(storeId)));
    }

    @GetMapping("/customer")
    @Operation(summary = "List the reviews written by the authenticated customer")
    public ResponseEntity<ApiResponse<Page<ReviewDto>>> mine(
            @PageableDefault(size = 20) Pageable pageable,
            @AuthenticationPrincipal JwtUserDetails user) {
        return ResponseEntity.ok(ApiResponse.success(reviewService.getCustomerReviews(user.getUserId(), pageable)));
    }
}
