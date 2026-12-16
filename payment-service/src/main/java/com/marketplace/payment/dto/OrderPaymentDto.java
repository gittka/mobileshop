package com.marketplace.payment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderPaymentDto {
    private Long id;
    private UUID orderId;
    private BigDecimal amount;
    private String currency;
    private Instant createdAt;
}
