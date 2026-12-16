package com.marketplace.admin.service;

import com.marketplace.admin.client.StoreClient;
import com.marketplace.admin.client.dto.ApiResponseWrapper;
import com.marketplace.admin.client.dto.PageResponseWrapper;
import com.marketplace.admin.client.dto.StoreViewDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Platform-wide statistics surfaced on the admin dashboard.
 *
 * <p>Counts are derived from store-service (the source of truth for a
 * store's state) by asking it for the first page of each status and reading
 * the reported total — {@code size=1} keeps the payload tiny while still
 * yielding an exact total.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AdminStatsService {

    private static final String[] STATUS_ORDER = {"PENDING", "ACTIVE", "SUSPENDED", "REJECTED", "CLOSED"};

    private final StoreClient storeClient;

    /** Exact store count per lifecycle status, in presentation order. */
    public Map<String, Long> storeStatusCounts() {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (String status : STATUS_ORDER) {
            counts.put(status, countByStatus(status));
        }
        return counts;
    }

    private long countByStatus(String status) {
        try {
            ApiResponseWrapper<PageResponseWrapper<StoreViewDto>> resp =
                    storeClient.storesByStatus(status, 0, 1);
            if (resp == null || !resp.isSuccess() || resp.getData() == null) {
                log.warn("store-service status count for {} was unavailable; reporting 0", status);
                return 0L;
            }
            return resp.getData().getTotalElements();
        } catch (RuntimeException e) {
            log.warn("countByStatus({}) failed: {}", status, e.getMessage());
            return 0L;
        }
    }

    /** Total units sold across all stores (platform-level sales signal). */
    public long totalPlatformSales() {
        try {
            ApiResponseWrapper<PageResponseWrapper<StoreViewDto>> resp =
                    storeClient.allStores(0, 500);
            if (resp == null || !resp.isSuccess() || resp.getData() == null
                    || resp.getData().getContent() == null) {
                return 0L;
            }
            long total = 0L;
            for (StoreViewDto store : resp.getData().getContent()) {
                if (store.getTotalSales() != null) {
                    total += store.getTotalSales();
                }
            }
            return total;
        } catch (RuntimeException e) {
            log.warn("totalPlatformSales() failed: {}", e.getMessage());
            return 0L;
        }
    }
}
