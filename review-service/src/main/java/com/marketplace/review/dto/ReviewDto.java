package com.marketplace.review.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Outbound view of a review. Product name / store name are enriched by the
 * catalog and store services where available; the review itself is the source
 * of truth for rating and content.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewDto {
    private UUID id;
    private UUID customerId;
    private UUID productId;
    private UUID storeId;
    private UUID orderId;
    private int rating;
    private String title;
    private String content;
    private boolean visible;
    private int flagCount;
    private java.time.Instant createdAt;
    private java.time.Instant updatedAt;

    /** Denormalized display fields filled by the service layer when feasible. */
    private String productName;
    private String storeName;
}
