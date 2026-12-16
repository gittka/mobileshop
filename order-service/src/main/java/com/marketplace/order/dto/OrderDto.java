package com.marketplace.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDto {
    private UUID id;
    private UUID customerId;
    private UUID storeId;
    private String status;
    private BigDecimal totalAmount;
    private String currency;
    private UUID shippingAddressId;
    private UUID billingAddressId;
    private List<OrderItemDto> items;
    private Instant createdAt;
    private Instant updatedAt;
}
