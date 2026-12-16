package com.marketplace.order.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class CartRequest {
    @NotNull
    private UUID productId;

    private UUID variantId;

    @NotNull
    private Integer quantity;
}
