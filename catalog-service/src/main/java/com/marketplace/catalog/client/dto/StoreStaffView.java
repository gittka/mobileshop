package com.marketplace.catalog.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.UUID;

/**
 * Local mirror of store-service's staff position ({@code StoreStaffDto}) —
 * catalog only needs the target store id to verify membership.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class StoreStaffView {
    private UUID id;
    private UUID storeId;
    private UUID userId;
    private String role;
    private Boolean isActive;
}
