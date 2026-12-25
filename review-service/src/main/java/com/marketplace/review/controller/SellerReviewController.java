package com.marketplace.review.controller;

import com.marketplace.common.dto.ApiResponse;
import com.marketplace.common.security.JwtUserDetails;
import com.marketplace.review.dto.ReviewDto;
import com.marketplace.review.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Tag(name = "Seller reviews", description = "Seller-side moderation of reviews on their own store")
@RestController
@RequestMapping("/api/v1/seller/reviews")
@RequiredArgsConstructor
public class SellerReviewController {

    private final ReviewService reviewService;

    @PreAuthorize("hasAnyRole('SELLER', 'ADMIN', 'SUPER_ADMIN')")
    @PostMapping("/{reviewId}/moderate")
    @Operation(summary = "Moderate a review",
            description = "Show or hide a review, and optionally increment its flag counter. " +
                    "The seller may only act on reviews of their own store.")
    public ResponseEntity<ApiResponse<ReviewDto>> moderate(
            @PathVariable("reviewId") UUID reviewId,
            @RequestParam(value = "visible", defaultValue = "true") boolean visible,
            @RequestParam(value = "flag", defaultValue = "false") boolean flag,
            @AuthenticationPrincipal JwtUserDetails seller) {
        return ResponseEntity.ok(ApiResponse.success(reviewService.moderateReview(seller, reviewId, visible, flag)));
    }
}
