package com.marketplace.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Payload carried inside {@code BaseEvent.data} on the {@code store.created} topic.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StoreCreatedEvent {
    private UUID storeId;
    private UUID ownerId;
    private String slug;
    private String name;
    private BigDecimal commissionRate;
    private Instant occurredAt;
}
