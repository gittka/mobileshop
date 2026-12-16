package com.marketplace.order.controller;

import com.marketplace.common.dto.ApiResponse;
import com.marketplace.common.security.JwtUserDetails;
import com.marketplace.order.dto.CartItemDto;
import com.marketplace.order.dto.CartRequest;
import com.marketplace.order.service.CartService;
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
@RequestMapping("/api/v1/cart")
@RequiredArgsConstructor
@Tag(name = "Cart API", description = "Customer shopping cart")
public class CartController {

    private final CartService cartService;

    @PostMapping("/items")
    @Operation(summary = "Add or increment an item in the cart")
    public ResponseEntity<ApiResponse<CartItemDto>> addItem(
            @Valid @RequestBody CartRequest request,
            @AuthenticationPrincipal JwtUserDetails user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(cartService.addItem(user, request)));
    }

    @GetMapping
    @Operation(summary = "List the current customer's cart")
    public ResponseEntity<ApiResponse<List<CartItemDto>>> getCart(@AuthenticationPrincipal JwtUserDetails user) {
        return ResponseEntity.ok(ApiResponse.success(cartService.getCart(user)));
    }

    @PatchMapping("/items/{id}")
    @Operation(summary = "Set the quantity of a cart line; a quantity below 1 removes the line")
    public ResponseEntity<ApiResponse<Void>> updateQuantity(
            @PathVariable UUID id,
            @RequestParam int quantity,
            @AuthenticationPrincipal JwtUserDetails user) {
        cartService.updateQuantity(user, id, quantity);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @DeleteMapping("/items/{id}")
    @Operation(summary = "Remove a line from the cart")
    public ResponseEntity<ApiResponse<Void>> removeItem(
            @PathVariable UUID id,
            @AuthenticationPrincipal JwtUserDetails user) {
        cartService.removeItem(user, id);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @DeleteMapping
    @Operation(summary = "Empty the cart")
    public ResponseEntity<ApiResponse<Void>> clearCart(@AuthenticationPrincipal JwtUserDetails user) {
        cartService.clearCart(user);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}
