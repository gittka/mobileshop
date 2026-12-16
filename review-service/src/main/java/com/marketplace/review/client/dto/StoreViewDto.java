package com.marketplace.review.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Local view of the store service's public contract — mirrors the StoreDto JSON
 * returned by {@code GET /api/v1/stores/{id}} (wrapped in ApiResponse) without
 * compile-coupling to the store jar.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class StoreViewDto {
    private UUID id;
    private String name;
    private String slug;
    private String status;
    private BigDecimal ratingAverage;
    private Integer ratingCount;
}
