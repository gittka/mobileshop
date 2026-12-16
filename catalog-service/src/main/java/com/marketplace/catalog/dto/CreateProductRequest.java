package com.marketplace.catalog.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Seller-facing request to publish a product into their own store.
 *
 * <p>Only the fields a seller controls are present; {@code slug} and {@code
 * sku} are optional here and derived server-side when omitted. The target
 * {@link #storeId} must be owned by (or staff of) the caller — enforced in
 * the service layer against store-service, never trusted from this request.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateProductRequest {

    @NotNull(message = "storeId is required")
    private UUID storeId;

    @NotNull(message = "categoryId is required")
    private UUID categoryId;

    private UUID brandId;

    @NotBlank(message = "name is required")
    @Size(max = 255)
    private String name;

    @Size(max = 255)
    private String slug;

    @Size(max = 5000)
    private String description;

    @Size(max = 500)
    private String shortDescription;

    @Size(max = 100)
    private String sku;

    /** Optional; defaults to DRAFT. Set to ACTIVE to publish immediately. */
    @Pattern(regexp = "DRAFT|ACTIVE|INACTIVE|ARCHIVED", message = "status must be one of DRAFT, ACTIVE, INACTIVE, ARCHIVED")
    private String status;

    /** Optional; defaults to VISIBLE. */
    @Pattern(regexp = "VISIBLE|HIDDEN|CATALOG_ONLY|SEARCH_ONLY|ARCHIVED",
            message = "visibility must be one of VISIBLE, HIDDEN, CATALOG_ONLY, SEARCH_ONLY, ARCHIVED")
    private String visibility;

    @NotNull(message = "basePrice is required")
    @DecimalMin(value = "0.0", message = "basePrice must not be negative")
    private BigDecimal basePrice;

    @DecimalMin(value = "0.0", message = "compareAtPrice must not be negative")
    private BigDecimal compareAtPrice;

    @DecimalMin(value = "0.0", message = "costPrice must not be negative")
    private BigDecimal costPrice;

    @Size(max = 3)
    private String currency;

    @NotNull
    private Boolean trackInventory;

    private Boolean continueSellingWhenOutOfStock;

    @Valid
    private List<ProductVariantRequest> variants;

    @Valid
    private List<ProductImageRequest> images;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductVariantRequest {
        @NotBlank
        @Size(max = 255)
        private String name;

        @Size(max = 100)
        private String sku;

        @NotNull
        @DecimalMin(value = "0.0")
        private BigDecimal price;

        @DecimalMin(value = "0.0")
        private BigDecimal compareAtPrice;

        @DecimalMin(value = "0.0")
        private BigDecimal costPrice;

        @Size(max = 100)
        private String barcode;

        @Min(0)
        private Integer inventoryQuantity;

        @Pattern(regexp = "DENY|CONTINUE", message = "inventoryPolicy must be DENY or CONTINUE")
        private String inventoryPolicy;

        private Boolean isDefault;

        @NotBlank
        private String status;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductImageRequest {
        @NotBlank
        @Size(max = 500)
        private String url;

        @Size(max = 255)
        private String altText;

        @Min(0)
        private Integer position;

        private Boolean isMain;
    }
}
