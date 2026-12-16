package com.marketplace.admin.dto;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

/**
 * Dashboard summary of the platform, aggregated live from the owning
 * services.
 */
@Data
@Builder
public class PlatformStatsDto {
    private Map<String, Long> storeStatusCounts;
    private long totalUnitsSold;
}
