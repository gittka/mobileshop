package com.marketplace.order.client.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Local mirror of the catalog service's {@code ProductVariantDto} contract,
 * containing only the fields the order service needs for server-side price
 * and stock recalculation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CatalogVariantViewDto {
    private UUID id;
    private String name;
    private String sku;
    private BigDecimal price;
    private BigDecimal compareAtPrice;
    private Integer inventoryQuantity;
}
