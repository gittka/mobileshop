package com.marketplace.admin.service;

import com.marketplace.admin.client.StoreClient;
import com.marketplace.admin.client.dto.ApiResponseWrapper;
import com.marketplace.admin.client.dto.PageResponseWrapper;
import com.marketplace.admin.client.dto.StoreViewDto;
import com.marketplace.common.security.JwtUserDetails;
import com.marketplace.common.exception.ForbiddenException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

/**
 * Read-through store browsing for administrators: the approval queue and
 * per-status views. The data still lives in store-service; this service is
 * a convenience passthrough that enforces the admin role and normalises the
 * paged result.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AdminStoreQueryService {

    private static final String ADMIN_ROLE = "ADMIN";

    private final StoreClient storeClient;

    private void requireAdmin(JwtUserDetails caller) {
        if (caller == null || caller.getRoles() == null || !caller.getRoles().contains(ADMIN_ROLE)) {
            throw new ForbiddenException("Admin access required");
        }
    }

    public ApiResponseWrapper<PageResponseWrapper<StoreViewDto>> storesByStatus(
            JwtUserDetails admin, String status, Pageable pageable) {
        requireAdmin(admin);
        return storeClient.storesByStatus(status, pageable.getPageNumber(), Math.min(pageable.getPageSize(), 50));
    }

    public ApiResponseWrapper<PageResponseWrapper<StoreViewDto>> allStores(JwtUserDetails admin, Pageable pageable) {
        requireAdmin(admin);
        return storeClient.allStores(pageable.getPageNumber(), Math.min(pageable.getPageSize(), 50));
    }
}
