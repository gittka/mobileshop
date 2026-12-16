package com.marketplace.catalog.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Seller-facing partial update of an existing product.
 *
 * <p>Every field is optional: {@code null} fields keep their current value.
 * When {@link #variants} or {@link #images} are present, the corresponding
 * collections are replaced wholesale (orphan removal). The target product's
 * store must be owned by (or staff of) the caller — enforced in the service
 * layer against store-service, never trusted from this request.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateProductRequest {

    @Size(max = 255)
    private String name;

    @Size(max = 5000)
    private String description;

    @Size(max = 500)
    private String shortDescription;

    @Pattern(regexp = "DRAFT|ACTIVE|INACTIVE|ARCHIVED", message = "status must be one of DRAFT, ACTIVE, INACTIVE, ARCHIVED")
    private String status;

    @Pattern(regexp = "VISIBLE|HIDDEN|CATALOG_ONLY|SEARCH_ONLY|ARCHIVED",
            message = "visibility must be one of VISIBLE, HIDDEN, CATALOG_ONLY, SEARCH_ONLY, ARCHIVED")
    private String visibility;

    @DecimalMin(value = "0.0", message = "basePrice must not be negative")
    private BigDecimal basePrice;

    @DecimalMin(value = "0.0", message = "compareAtPrice must not be negative")
    private BigDecimal compareAtPrice;

    @DecimalMin(value = "0.0", message = "costPrice must not be negative")
    private BigDecimal costPrice;

    @Size(max = 3)
    private String currency;

    private Boolean trackInventory;

    private Boolean continueSellingWhenOutOfStock;

    private UUID categoryId;

    private UUID brandId;

    @Valid
    private List<CreateProductRequest.ProductVariantRequest> variants;

    @Valid
    private List<CreateProductRequest.ProductImageRequest> images;
}
