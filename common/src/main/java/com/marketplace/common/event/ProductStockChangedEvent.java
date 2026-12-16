package com.marketplace.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Payload carried inside {@code BaseEvent.data} on the {@code product.stock.changed} topic.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductStockChangedEvent {
    private UUID productId;
    private UUID variantId;
    private UUID storeId;
    private int previousQuantity;
    private int newQuantity;
    private Instant occurredAt;
}
