package com.marketplace.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Payload carried inside {@code BaseEvent.data} on the {@code store.status.changed}
 * topic when a store transition to {@code ACTIVE}.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StoreApprovedEvent {
    private UUID storeId;
    private UUID ownerId;
    private UUID approvedBy;
    private Instant occurredAt;
}
