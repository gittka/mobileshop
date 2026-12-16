package com.marketplace.admin.controller;

import com.marketplace.admin.dto.AuditLogDto;
import com.marketplace.admin.entity.AuditEntityType;
import com.marketplace.admin.entity.AuditLog;
import com.marketplace.admin.repository.AuditLogRepository;
import com.marketplace.common.dto.ApiResponse;
import com.marketplace.common.dto.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Read access to the moderation audit trail. Rows are append-only and the
 * endpoints are read-only: an administrator can review who did what, but
 * the trail itself can never be altered through this service.
 */
@RestController
@RequestMapping("/api/v1/admin/audit")
@RequiredArgsConstructor
@Tag(name = "Admin Audit", description = "Moderation audit trail")
public class AdminAuditController {

    private final AuditLogRepository auditLogRepository;

    @GetMapping
    @Operation(summary = "List moderation actions")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<AuditLogDto>>> all(
            @PageableDefault(size = 50, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<AuditLogDto> page = auditLogRepository.findAll(pageable).map(AuditLogDto::from);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.fromPage(page)));
    }

    @GetMapping("/store/{storeId}")
    @Operation(summary = "Moderation history for a store")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<AuditLogDto>>> forStore(
            @PathVariable UUID storeId,
            @PageableDefault(size = 50) Pageable pageable) {
        Page<AuditLogDto> page =
                auditLogRepository.findByEntityTypeAndEntityId(AuditEntityType.STORE, storeId, pageable)
                        .map(AuditLogDto::from);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.fromPage(page)));
    }
}
