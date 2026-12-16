package com.marketplace.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Payload carried inside {@code BaseEvent.data} on the {@code product.published} topic.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductPublishedEvent {
    private UUID productId;
    private UUID storeId;
    private String sku;
    private String name;
    private String slug;
    private Instant occurredAt;
}
