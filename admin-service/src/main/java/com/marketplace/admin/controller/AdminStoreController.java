package com.marketplace.admin.controller;

import com.marketplace.admin.client.dto.ApiResponseWrapper;
import com.marketplace.admin.client.dto.PageResponseWrapper;
import com.marketplace.admin.client.dto.StoreViewDto;
import com.marketplace.admin.dto.PlatformStatsDto;
import com.marketplace.admin.dto.RejectStoreRequest;
import com.marketplace.admin.service.AdminModerationService;
import com.marketplace.admin.service.AdminStoreQueryService;
import com.marketplace.admin.service.AdminStatsService;
import com.marketplace.common.dto.ApiResponse;
import com.marketplace.common.security.JwtUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Store moderation and dashboard endpoints, all gated to the ADMIN role.
 *
 * <p>State changes are delegated to store-service and journaled in the local
 * audit trail; reads are passthroughs to store-service; and there is
 * deliberately no endpoint that grants or changes a user's role — an
 * administrator cannot promote themselves or another user here.
 */
@RestController
@RequestMapping("/api/v1/admin/stores")
@RequiredArgsConstructor
@Tag(name = "Admin Stores", description = "Store moderation, approval queue and stats")
public class AdminStoreController {

    private final AdminModerationService moderationService;
    private final AdminStoreQueryService storeQueryService;
    private final AdminStatsService statsService;

    @GetMapping("/queue")
    @Operation(summary = "Stores awaiting approval")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResponseWrapper<StoreViewDto>>> queue(
            @AuthenticationPrincipal JwtUserDetails admin,
            @PageableDefault(size = 50) Pageable pageable) {
        // The approval queue is exactly the PENDING status view.
        PageResponseWrapper<StoreViewDto> page = storeQueryService.storesByStatus(admin, "PENDING", pageable).getData();
        return ResponseEntity.ok(ApiResponse.success(page));
    }

    @GetMapping
    @Operation(summary = "Browse all stores (admin)")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResponseWrapper<StoreViewDto>>> allStores(
            @AuthenticationPrincipal JwtUserDetails admin,
            @PageableDefault(size = 50) Pageable pageable) {
        ApiResponseWrapper<PageResponseWrapper<StoreViewDto>> resp =
                storeQueryService.allStores(admin, pageable);
        return ResponseEntity.ok(ApiResponse.success(resp.getData(), resp.getMessage()));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Stores in a given lifecycle status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResponseWrapper<StoreViewDto>>> byStatus(
            @AuthenticationPrincipal JwtUserDetails admin,
            @PathVariable String status,
            @PageableDefault(size = 50) Pageable pageable) {
        ApiResponseWrapper<PageResponseWrapper<StoreViewDto>> resp =
                storeQueryService.storesByStatus(admin, status, pageable);
        return ResponseEntity.ok(ApiResponse.success(resp.getData(), resp.getMessage()));
    }

    @PostMapping("/{storeId}/approve")
    @Operation(summary = "Approve a store")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<StoreViewDto>> approve(
            @AuthenticationPrincipal JwtUserDetails admin,
            @PathVariable UUID storeId) {
        StoreViewDto approved = moderationService.approveStore(admin, storeId);
        return ResponseEntity.ok(ApiResponse.success(approved, "Store approved successfully"));
    }

    @PostMapping("/{storeId}/reject")
    @Operation(summary = "Reject a store with a reason")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<StoreViewDto>> reject(
            @AuthenticationPrincipal JwtUserDetails admin,
            @PathVariable UUID storeId,
            @Valid @RequestBody RejectStoreRequest request) {
        StoreViewDto rejected = moderationService.rejectStore(admin, storeId, request.getReason());
        return ResponseEntity.ok(ApiResponse.success(rejected, "Store rejected"));
    }

    @PostMapping("/{storeId}/suspend")
    @Operation(summary = "Suspend a store")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<StoreViewDto>> suspend(
            @AuthenticationPrincipal JwtUserDetails admin,
            @PathVariable UUID storeId) {
        StoreViewDto suspended = moderationService.suspendStore(admin, storeId);
        return ResponseEntity.ok(ApiResponse.success(suspended, "Store suspended"));
    }

    @PostMapping("/{storeId}/activate")
    @Operation(summary = "Activate a store")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<StoreViewDto>> activate(
            @AuthenticationPrincipal JwtUserDetails admin,
            @PathVariable UUID storeId) {
        StoreViewDto activated = moderationService.activateStore(admin, storeId);
        return ResponseEntity.ok(ApiResponse.success(activated, "Store activated"));
    }
}
