package com.marketplace.admin.service;

import com.marketplace.admin.client.StoreClient;
import com.marketplace.admin.client.dto.ApiResponseWrapper;
import com.marketplace.admin.client.dto.StoreViewDto;
import com.marketplace.admin.entity.AuditEntityType;
import com.marketplace.admin.entity.AuditLog;
import com.marketplace.admin.repository.AuditLogRepository;
import com.marketplace.common.exception.ForbiddenException;
import com.marketplace.common.security.JwtUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * Store moderation: delegates the actual state change to store-service (the
 * owner of a store's lifecycle) and records an immutable audit row for it.
 *
 * <p>The caller's ADMIN role is re-checked here as a second line of defence
 * even though the gateway already gates the route — if the trust header ever
 * reaches this service with a non-admin principal, the action is refused and
 * nothing is recorded.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AdminModerationService {

    private static final String ADMIN_ROLE = "ADMIN";

    private final StoreClient storeClient;
    private final AuditLogRepository auditLogRepository;

    @Transactional
    public StoreViewDto approveStore(JwtUserDetails admin, UUID storeId) {
        requireAdmin(admin);
        ApiResponseWrapper<StoreViewDto> resp = storeClient.approveStore(storeId);
        requireSuccess(resp, "approve");
        record(admin, storeId, "APPROVE", "Store approved by admin " + admin.getUserId());
        return resp.getData();
    }

    @Transactional
    public StoreViewDto rejectStore(JwtUserDetails admin, UUID storeId, String reason) {
        requireAdmin(admin);
        ApiResponseWrapper<StoreViewDto> resp = storeClient.rejectStore(storeId, reason);
        requireSuccess(resp, "reject");
        record(admin, storeId, "REJECT", "Store rejected: " + reason);
        return resp.getData();
    }

    @Transactional
    public StoreViewDto suspendStore(JwtUserDetails admin, UUID storeId) {
        requireAdmin(admin);
        ApiResponseWrapper<StoreViewDto> resp = storeClient.suspendStore(storeId);
        requireSuccess(resp, "suspend");
        record(admin, storeId, "SUSPEND", "Store suspended by admin " + admin.getUserId());
        return resp.getData();
    }

    @Transactional
    public StoreViewDto activateStore(JwtUserDetails admin, UUID storeId) {
        requireAdmin(admin);
        ApiResponseWrapper<StoreViewDto> resp = storeClient.activateStore(storeId);
        requireSuccess(resp, "activate");
        record(admin, storeId, "ACTIVATE", "Store re-activated by admin " + admin.getUserId());
        return resp.getData();
    }

    private void requireAdmin(JwtUserDetails caller) {
        if (caller == null
                || caller.getRoles() == null
                || !caller.getRoles().contains(ADMIN_ROLE)) {
            throw new ForbiddenException("Admin access required");
        }
    }

    private void requireSuccess(ApiResponseWrapper<StoreViewDto> resp, String action) {
        if (resp == null) {
            throw new IllegalStateException("store-service returned no response for " + action);
        }
        if (!resp.isSuccess()) {
            log.warn("store-service rejected {} : {}", action, resp.getMessage());
            throw new IllegalStateException(
                    "Store " + action + " failed: " + resp.getMessage());
        }
    }

    private void record(JwtUserDetails admin, UUID storeId, String action, String detail) {
        auditLogRepository.save(AuditLog.builder()
                .entityType(AuditEntityType.STORE)
                .entityId(storeId)
                .action(action)
                .actorId(admin.getUserId())
                .detail(detail)
                .createdAt(Instant.now())
                .build());
    }
}
