package com.marketplace.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Payload carried inside {@code BaseEvent.data} on the {@code payment.completed} topic.
 * Consumed by the order, store and notification services.
 *
 * <p>Payments in this build are explicitly simulated demonstration payments; the
 * event must be interpreted accordingly and never presented as a real bank charge.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentCompletedEvent {
    private UUID paymentId;
    private UUID orderId;
    private UUID customerId;
    private UUID storeId;
    private BigDecimal amount;
    private String currency;
    private String method;
    private boolean simulated;
    private String providerRef;
    private Instant occurredAt;
}
