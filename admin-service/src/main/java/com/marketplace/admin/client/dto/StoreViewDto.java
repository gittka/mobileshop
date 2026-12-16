package com.marketplace.admin.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Read-only view of a store as returned by store-service admin endpoints.
 * Only the fields an administrator actually inspects when moderating are
 * mirrored; unknown extra fields are ignored so the two services can evolve
 * independently.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class StoreViewDto {
    private UUID id;
    private UUID ownerId;
    private String name;
    private String slug;
    private String status;
    private Boolean isActive;
    private String rejectionReason;
    private BigDecimal ratingAverage;
    private Integer ratingCount;
    private Long totalSales;
    private Integer totalProducts;
    private LocalDateTime createdAt;
}
