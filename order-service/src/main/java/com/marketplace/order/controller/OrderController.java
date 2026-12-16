package com.marketplace.order.controller;

import com.marketplace.common.dto.ApiResponse;
import com.marketplace.common.security.JwtUserDetails;
import com.marketplace.order.dto.CreateOrderRequest;
import com.marketplace.order.dto.OrderDto;
import com.marketplace.order.entity.Order;
import com.marketplace.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Tag(name = "Order API", description = "Customer order endpoints")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @Operation(summary = "Create an order", description = "Totals are recomputed server-side from catalog reference data; amounts from the client are ignored.")
    public ResponseEntity<ApiResponse<OrderDto>> createOrder(
            @Valid @RequestBody CreateOrderRequest request,
            @AuthenticationPrincipal JwtUserDetails user) {
        OrderDto order = orderService.createOrder(user, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(order, "Order created"));
    }

    @GetMapping
    @Operation(summary = "List the current customer's orders")
    public ResponseEntity<ApiResponse<List<OrderDto>>> myOrders(@AuthenticationPrincipal JwtUserDetails user) {
        return ResponseEntity.ok(ApiResponse.success(orderService.getOrdersByCustomer(user)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one of the current customer's orders",
            description = "Customers can only ever see orders that belong to them.")
    public ResponseEntity<ApiResponse<OrderDto>> getOrder(
            @PathVariable UUID id,
            @AuthenticationPrincipal JwtUserDetails user) {
        return ResponseEntity.ok(ApiResponse.success(orderService.getOrderById(user, id)));
    }

    @GetMapping("/eligible/review")
    @Operation(summary = "Check review eligibility",
            description = "Strict yes/no: does the caller have a DELIVERED order (optionally a specific one) "
                    + "containing the product? The caller may only query their own eligibility — cross-customer "
                    + "probes are rejected. Used by the review service to enforce proof-of-purchase.")
    public ResponseEntity<ApiResponse<Boolean>> reviewEligibility(
            @RequestParam("customerId") UUID customerId,
            @RequestParam("productId") UUID productId,
            @RequestParam(value = "orderId", required = false) UUID orderId,
            @AuthenticationPrincipal JwtUserDetails user) {
        return ResponseEntity.ok(ApiResponse.success(orderService.isReviewEligible(user, customerId, productId, orderId)));
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancel an order", description = "Only the owning customer may cancel, and only while it is still PENDING.")
    public ResponseEntity<ApiResponse<OrderDto>> cancelOrder(
            @PathVariable UUID id,
            @AuthenticationPrincipal JwtUserDetails user) {
        OrderDto order = orderService.getOrderById(user, id);
        if (!Order.OrderStatus.PENDING.name().equals(order.getStatus())) {
            throw new com.marketplace.common.exception.BusinessRuleViolationException(
                    "Only pending orders can be cancelled");
        }
        return ResponseEntity.ok(ApiResponse.success(orderService.updateStatus(id, Order.OrderStatus.CANCELLED)));
    }
}
