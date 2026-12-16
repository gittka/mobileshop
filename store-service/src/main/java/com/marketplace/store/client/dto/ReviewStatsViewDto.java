package com.marketplace.store.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

/** Local view of the review service's store-level aggregate stats. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ReviewStatsViewDto {
    private UUID productId;
    private long reviewCount;
    private BigDecimal averageRating;
}
