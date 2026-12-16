package com.marketplace.order.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class CreateOrderRequest {
    @NotNull
    private UUID storeId;

    @NotEmpty
    private List<OrderItemRequest> items;

    private UUID shippingAddressId;
    private UUID billingAddressId;

    @Data
    public static class OrderItemRequest {
        @NotNull
        private UUID productId;

        @NotNull
        private UUID variantId;

        @NotNull
        private Integer quantity;
    }
}
