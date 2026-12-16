package com.marketplace.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Payload carried inside {@code BaseEvent.data} on the {@code order.created} topic.
 * Consumed by the payment, store, notification and messaging services.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderCreatedEvent {

    private UUID orderId;
    private UUID customerId;
    private UUID storeId;
    private String orderNumber;

    private BigDecimal subtotal;
    private BigDecimal shippingCost;
    private BigDecimal discount;
    private BigDecimal total;
    private String currency;

    private List<OrderItemRef> items;
    private String customerNote;
    private Instant occurredAt;

    /**
     * Minimal, serializable reference to an order line. Full price/stock data lives
     * in the catalog; this keeps the event small and decoupled.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItemRef {
        private UUID productId;
        private UUID variantId;
        private String sku;
        private String name;
        private int quantity;
        private BigDecimal unitPrice;
    }
}
