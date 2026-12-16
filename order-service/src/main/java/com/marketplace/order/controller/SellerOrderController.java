package com.marketplace.order.controller;

import com.marketplace.common.dto.ApiResponse;
import com.marketplace.common.security.JwtUserDetails;
import com.marketplace.order.dto.OrderDto;
import com.marketplace.order.entity.Order;
import com.marketplace.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Seller-side order management: a seller sees and updates only the orders of
 * their own store.
 */
@RestController
@RequestMapping("/api/v1/seller/orders")
@RequiredArgsConstructor
@Tag(name = "Seller Order API", description = "Order endpoints for store owners")
public class SellerOrderController {

    private final OrderService orderService;

    @GetMapping
    @Operation(summary = "List orders for the seller's store")
    public ResponseEntity<ApiResponse<List<OrderDto>>> storeOrders(@AuthenticationPrincipal JwtUserDetails user) {
        return ResponseEntity.ok(ApiResponse.success(orderService.getOrdersByStore(user.getStoreId())));
    }

    @PostMapping("/{id}/status")
    @Operation(summary = "Update the status of one of the store's orders",
            description = "Only allowed while the order belongs to the authenticated user's store.")
    public ResponseEntity<ApiResponse<OrderDto>> updateStatus(
            @PathVariable UUID id,
            @RequestParam Order.OrderStatus status,
            @AuthenticationPrincipal JwtUserDetails user) {
        OrderDto updated = orderService.updateStatusForStore(id, status, user);
        return ResponseEntity.ok(ApiResponse.success(updated));
    }
}
