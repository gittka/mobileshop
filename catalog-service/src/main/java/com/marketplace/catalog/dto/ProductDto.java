package com.marketplace.catalog.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductDto {
    private UUID id;
    private UUID storeId;
    private CategoryDto category;
    private BrandSummaryDto brand;
    private String name;
    private String slug;
    private String description;
    private String shortDescription;
    private String sku;
    private String status;
    private String visibility;
    private BigDecimal basePrice;
    private BigDecimal compareAtPrice;
    private String currency;
    private Boolean trackInventory;
    private Integer totalStock;
    private List<ProductVariantDto> variants;
    private List<ProductImageDto> images;
    private List<ProductAttributeDto> attributes;
    private Instant createdAt;
    private Instant updatedAt;
}
