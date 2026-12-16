package com.marketplace.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Payload carried inside {@code BaseEvent.data} on the {@code order.status.changed} topic.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderStatusChangedEvent {
    private UUID orderId;
    private UUID customerId;
    private UUID storeId;
    private String orderNumber;
    private String fromStatus;
    private String toStatus;
    private String reason;
    private BigDecimal total;
    private String currency;
    private Instant occurredAt;
}
