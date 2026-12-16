package com.marketplace.order.client.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Local mirror of the catalog service's {@code ProductDto} contract.
 *
 * <p>Declared locally (rather than pulling the catalog-service jar) so the two
 * services stay independently deployable; Feign deserializes the JSON into
 * this view. Only the fields the order service needs are present.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CatalogProductViewDto {
    private UUID id;
    private UUID storeId;
    private String name;
    private String slug;
    private String sku;
    private String status;
    private String visibility;
    private BigDecimal basePrice;
    private String currency;
    private Boolean trackInventory;
    private List<CatalogVariantViewDto> variants;
}
