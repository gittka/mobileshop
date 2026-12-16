package com.marketplace.catalog.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Local mirror of store-service's {@code StoreDto} — only the fields catalog
 * needs for ownership verification. A local copy keeps this service
 * compile-decoupled from the store-service jar.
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
    private BigDecimal commissionRate;
}
