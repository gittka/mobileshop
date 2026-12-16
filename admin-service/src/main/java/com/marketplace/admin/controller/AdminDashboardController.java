package com.marketplace.admin.controller;

import com.marketplace.admin.dto.PlatformStatsDto;
import com.marketplace.admin.service.AdminStatsService;
import com.marketplace.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Platform dashboard figures for the admin console: store counts by lifecycle
 * status and the total units sold. All are read-only and derived live from
 * the owning services, so the console never shows stale numbers.
 */
@RestController
@RequestMapping("/api/v1/admin/dashboard")
@RequiredArgsConstructor
@Tag(name = "Admin Dashboard", description = "Platform statistics")
public class AdminDashboardController {

    private final AdminStatsService statsService;

    @GetMapping("/stats")
    @Operation(summary = "Platform statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PlatformStatsDto>> stats() {
        PlatformStatsDto stats = PlatformStatsDto.builder()
                .storeStatusCounts(statsService.storeStatusCounts())
                .totalUnitsSold(statsService.totalPlatformSales())
                .build();
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
}
