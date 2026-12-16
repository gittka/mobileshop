package com.marketplace.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Payload carried inside {@code BaseEvent.data} on the {@code store.status.changed}
 * topic when a store is {@code REJECTED} or {@code SUSPENDED}.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StoreRejectedEvent {
    private UUID storeId;
    private UUID ownerId;
    private UUID rejectedBy;
    private String reason;
    private Instant occurredAt;
}
