package com.marketplace.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartItemDto {
    private UUID id;
    private UUID productId;
    private UUID variantId;
    private Integer quantity;
    private String productName;
    private String sku;
    private BigDecimal unitPrice;
    private BigDecimal lineTotal;
}
