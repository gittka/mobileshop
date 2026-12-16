package com.marketplace.review.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Local view of the catalog service's public product contract — mirrors the
 * JSON returned by {@code GET /api/v1/products/{id}} without compile-coupling
 * to the catalog jar.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CatalogProductViewDto {
    private UUID id;
    private UUID storeId;
    private String name;
    private String slug;
    private String sku;
    private String status;
    private String currency;
    private BigDecimal basePrice;
    private List<Object> variants;
}
