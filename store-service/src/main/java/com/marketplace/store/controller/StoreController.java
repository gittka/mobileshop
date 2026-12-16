package com.marketplace.store.controller;

import com.marketplace.common.dto.ApiResponse;
import com.marketplace.common.dto.PageResponse;
import com.marketplace.common.security.JwtUserDetails;
import com.marketplace.store.dto.StoreDto;
import com.marketplace.store.dto.StoreStaffDto;
import com.marketplace.store.entity.Store;
import com.marketplace.store.service.StoreService;
import com.marketplace.store.service.StoreFollowerService;
import com.marketplace.store.service.StoreStaffService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/stores")
@RequiredArgsConstructor
@Tag(name = "Stores", description = "Store management and discovery")
public class StoreController {

    private final StoreService storeService;
    private final StoreStaffService staffService;
    private final StoreFollowerService followerService;

    // ==================== Seller Endpoints ====================

    @PostMapping
    @Operation(summary = "Create a new store")
    public ResponseEntity<ApiResponse<StoreDto>> createStore(
            @AuthenticationPrincipal JwtUserDetails userDetails,
            @Valid @RequestBody StoreDto storeDto) {
        StoreDto created = storeService.createStore(userDetails.getUserId(), storeDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(created, "Store created successfully"));
    }

    @GetMapping("/my")
    @Operation(summary = "Get current user's stores")
    public ResponseEntity<ApiResponse<PageResponse<StoreDto>>> getMyStores(
            @AuthenticationPrincipal JwtUserDetails userDetails,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<StoreDto> stores = storeService.getUserStores(userDetails.getUserId(), pageable);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.fromPage(stores)));
    }

    @GetMapping("/my/{storeId}")
    @Operation(summary = "Get specific store owned by current user")
    public ResponseEntity<ApiResponse<StoreDto>> getMyStore(
            @AuthenticationPrincipal JwtUserDetails userDetails,
            @PathVariable UUID storeId) {
        StoreDto store = storeService.getStore(storeId);
        if (!store.getOwnerId().equals(userDetails.getUserId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.error("Access denied"));
        }
        return ResponseEntity.ok(ApiResponse.success(store));
    }

    @PutMapping("/{storeId}")
    @Operation(summary = "Update store (owner only)")
    public ResponseEntity<ApiResponse<StoreDto>> updateStore(
            @AuthenticationPrincipal JwtUserDetails userDetails,
            @PathVariable UUID storeId,
            @Valid @RequestBody StoreDto storeDto) {
        StoreDto updated = storeService.updateStore(storeId, userDetails.getUserId(), storeDto);
        return ResponseEntity.ok(ApiResponse.success(updated, "Store updated successfully"));
    }

    @DeleteMapping("/{storeId}")
    @Operation(summary = "Delete store (owner only)")
    public ResponseEntity<ApiResponse<Void>> deleteStore(
            @AuthenticationPrincipal JwtUserDetails userDetails,
            @PathVariable UUID storeId) {
        storeService.deleteStore(storeId, userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.success(null, "Store deleted successfully"));
    }

    // ==================== Staff Management ====================

    @PostMapping("/{storeId}/staff")
    @Operation(summary = "Invite staff member")
    public ResponseEntity<ApiResponse<StoreStaffDto>> inviteStaff(
            @AuthenticationPrincipal JwtUserDetails userDetails,
            @PathVariable UUID storeId,
            @Valid @RequestBody StoreStaffDto staffDto) {
        StoreStaffDto invited = staffService.inviteStaff(storeId, userDetails.getUserId(), staffDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(invited, "Staff invited successfully"));
    }

    @PutMapping("/{storeId}/staff/{staffId}")
    @Operation(summary = "Update staff role/permissions")
    public ResponseEntity<ApiResponse<StoreStaffDto>> updateStaff(
            @AuthenticationPrincipal JwtUserDetails userDetails,
            @PathVariable UUID storeId,
            @PathVariable UUID staffId,
            @Valid @RequestBody StoreStaffDto staffDto) {
        StoreStaffDto updated = staffService.updateStaffRole(storeId, userDetails.getUserId(), staffId, staffDto);
        return ResponseEntity.ok(ApiResponse.success(updated, "Staff updated successfully"));
    }

    @DeleteMapping("/{storeId}/staff/{staffId}")
    @Operation(summary = "Remove staff member")
    public ResponseEntity<ApiResponse<Void>> removeStaff(
            @AuthenticationPrincipal JwtUserDetails userDetails,
            @PathVariable UUID storeId,
            @PathVariable UUID staffId) {
        staffService.removeStaff(storeId, userDetails.getUserId(), staffId);
        return ResponseEntity.ok(ApiResponse.success(null, "Staff removed successfully"));
    }

    @GetMapping("/{storeId}/staff")
    @Operation(summary = "Get store staff")
    public ResponseEntity<ApiResponse<List<StoreStaffDto>>> getStoreStaff(
            @AuthenticationPrincipal JwtUserDetails userDetails,
            @PathVariable UUID storeId) {
        List<StoreStaffDto> staff = staffService.getStoreStaff(storeId);
        return ResponseEntity.ok(ApiResponse.success(staff));
    }

    @GetMapping("/staff/my")
    @Operation(summary = "Get current user's staff positions")
    public ResponseEntity<ApiResponse<List<StoreStaffDto>>> getMyStaffPositions(
            @AuthenticationPrincipal JwtUserDetails userDetails) {
        List<StoreStaffDto> positions = staffService.getUserStores(userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.success(positions));
    }

    @PostMapping("/staff/{storeId}/accept")
    @Operation(summary = "Accept store staff invitation")
    public ResponseEntity<ApiResponse<StoreStaffDto>> acceptInvitation(
            @AuthenticationPrincipal JwtUserDetails userDetails,
            @PathVariable UUID storeId) {
        StoreStaffDto accepted = staffService.acceptInvitation(storeId, userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.success(accepted, "Invitation accepted successfully"));
    }

    // ==================== Follow/Unfollow ====================

    @PostMapping("/{storeId}/follow")
    @Operation(summary = "Follow a store")
    public ResponseEntity<ApiResponse<Void>> followStore(
            @AuthenticationPrincipal JwtUserDetails userDetails,
            @PathVariable UUID storeId) {
        followerService.followStore(storeId, userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.success(null, "Store followed successfully"));
    }

    @DeleteMapping("/{storeId}/follow")
    @Operation(summary = "Unfollow a store")
    public ResponseEntity<ApiResponse<Void>> unfollowStore(
            @AuthenticationPrincipal JwtUserDetails userDetails,
            @PathVariable UUID storeId) {
        followerService.unfollowStore(storeId, userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.success(null, "Store unfollowed successfully"));
    }

    @GetMapping("/{storeId}/follow/status")
    @Operation(summary = "Check if current user follows store")
    public ResponseEntity<ApiResponse<Boolean>> getFollowStatus(
            @AuthenticationPrincipal JwtUserDetails userDetails,
            @PathVariable UUID storeId) {
        boolean isFollowing = followerService.isFollowing(storeId, userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.success(isFollowing));
    }

    // ==================== Public/Discovery Endpoints ====================

    @GetMapping("/{storeId}")
    @Operation(summary = "Get store by ID (public)")
    public ResponseEntity<ApiResponse<StoreDto>> getStore(@PathVariable UUID storeId) {
        StoreDto store = storeService.getStore(storeId);
        return ResponseEntity.ok(ApiResponse.success(store));
    }

    @GetMapping("/slug/{slug}")
    @Operation(summary = "Get store by slug (public)")
    public ResponseEntity<ApiResponse<StoreDto>> getStoreBySlug(@PathVariable String slug) {
        StoreDto store = storeService.getStoreBySlug(slug);
        return ResponseEntity.ok(ApiResponse.success(store));
    }

    @GetMapping
    @Operation(summary = "Search active stores")
    public ResponseEntity<ApiResponse<PageResponse<StoreDto>>> searchStores(
            @RequestParam(required = false) String q,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<StoreDto> stores;
        if (q != null && !q.trim().isEmpty()) {
            stores = storeService.searchActiveStores(q.trim(), pageable);
        } else {
            stores = storeService.getActiveStores(pageable);
        }
        return ResponseEntity.ok(ApiResponse.success(PageResponse.fromPage(stores)));
    }

    @GetMapping("/top-rated")
    @Operation(summary = "Get top rated stores")
    public ResponseEntity<ApiResponse<PageResponse<StoreDto>>> getTopRatedStores(
            @PageableDefault(size = 20) Pageable pageable) {
        Page<StoreDto> stores = storeService.getTopRatedStores(pageable);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.fromPage(stores)));
    }

    @GetMapping("/top-selling")
    @Operation(summary = "Get top selling stores")
    public ResponseEntity<ApiResponse<PageResponse<StoreDto>>> getTopSellingStores(
            @PageableDefault(size = 20) Pageable pageable) {
        Page<StoreDto> stores = storeService.getTopSellingStores(pageable);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.fromPage(stores)));
    }

    @GetMapping("/newest")
    @Operation(summary = "Get newest stores")
    public ResponseEntity<ApiResponse<PageResponse<StoreDto>>> getNewestStores(
            @PageableDefault(size = 20) Pageable pageable) {
        Page<StoreDto> stores = storeService.getNewestStores(pageable);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.fromPage(stores)));
    }

    // ==================== Admin Endpoints ====================

    @GetMapping("/admin/all")
    @Operation(summary = "Get all stores (admin)")
    public ResponseEntity<ApiResponse<PageResponse<StoreDto>>> getAllStoresAdmin(
            @AuthenticationPrincipal JwtUserDetails userDetails,
            @PageableDefault(size = 50) Pageable pageable) {
        // Check admin role
        if (!userDetails.getRoles().contains("ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.error("Admin access required"));
        }
        Page<StoreDto> stores = storeService.getAllStores(pageable);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.fromPage(stores)));
    }

    @GetMapping("/admin/status/{status}")
    @Operation(summary = "Get stores by status (admin)")
    public ResponseEntity<ApiResponse<PageResponse<StoreDto>>> getStoresByStatusAdmin(
            @AuthenticationPrincipal JwtUserDetails userDetails,
            @PathVariable Store.StoreStatus status,
            @PageableDefault(size = 50) Pageable pageable) {
        if (!userDetails.getRoles().contains("ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.error("Admin access required"));
        }
        Page<StoreDto> stores = storeService.getStoresByStatus(status, pageable);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.fromPage(stores)));
    }

    @PostMapping("/admin/{storeId}/approve")
    @Operation(summary = "Approve store (admin)")
    public ResponseEntity<ApiResponse<StoreDto>> approveStore(
            @AuthenticationPrincipal JwtUserDetails userDetails,
            @PathVariable UUID storeId) {
        if (!userDetails.getRoles().contains("ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.error("Admin access required"));
        }
        StoreDto approved = storeService.approveStore(storeId, userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.success(approved, "Store approved successfully"));
    }

    @PostMapping("/admin/{storeId}/reject")
    @Operation(summary = "Reject store (admin)")
    public ResponseEntity<ApiResponse<StoreDto>> rejectStore(
            @AuthenticationPrincipal JwtUserDetails userDetails,
            @PathVariable UUID storeId,
            @RequestParam String reason) {
        if (!userDetails.getRoles().contains("ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.error("Admin access required"));
        }
        StoreDto rejected = storeService.rejectStore(storeId, userDetails.getUserId(), reason);
        return ResponseEntity.ok(ApiResponse.success(rejected, "Store rejected"));
    }

    @PostMapping("/admin/{storeId}/suspend")
    @Operation(summary = "Suspend store (admin)")
    public ResponseEntity<ApiResponse<StoreDto>> suspendStore(
            @AuthenticationPrincipal JwtUserDetails userDetails,
            @PathVariable UUID storeId) {
        if (!userDetails.getRoles().contains("ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.error("Admin access required"));
        }
        StoreDto suspended = storeService.suspendStore(storeId, userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.success(suspended, "Store suspended"));
    }

    @PostMapping("/admin/{storeId}/activate")
    @Operation(summary = "Activate store (admin)")
    public ResponseEntity<ApiResponse<StoreDto>> activateStore(
            @AuthenticationPrincipal JwtUserDetails userDetails,
            @PathVariable UUID storeId) {
        if (!userDetails.getRoles().contains("ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.error("Admin access required"));
        }
        StoreDto activated = storeService.activateStore(storeId, userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.success(activated, "Store activated"));
    }
}