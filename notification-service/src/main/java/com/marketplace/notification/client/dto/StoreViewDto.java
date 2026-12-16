package com.marketplace.notification.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.UUID;

/**
 * Minimal store view as returned by the store service's public lookup
 * endpoint ({@code /api/v1/stores/{id}}). Only the fields needed to
 * address seller-side notifications are kept.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class StoreViewDto {
    private UUID id;
    private UUID ownerId;
    private String name;
    private String slug;
}
