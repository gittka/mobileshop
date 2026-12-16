package com.marketplace.review.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

/** Aggregate statistics for one product's public reviews. */
@Data
@Builder
public class ProductReviewStatsDto {
    private UUID productId;
    private long reviewCount;
    private BigDecimal averageRating;
    private int[] ratingDistribution; // index 0 = 1 star ... index 4 = 5 stars
}
