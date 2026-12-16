package com.marketplace.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Payload carried inside {@code BaseEvent.data} on the {@code product.created} topic.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductCreatedEvent {
    private UUID productId;
    private UUID storeId;
    private UUID categoryId;
    private UUID brandId;
    private String sku;
    private String name;
    private String slug;
    private BigDecimal basePrice;
    private String currency;
    private String status;
    private Instant occurredAt;
}
