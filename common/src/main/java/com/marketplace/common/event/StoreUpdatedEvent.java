package com.marketplace.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Payload carried inside {@code BaseEvent.data} on the {@code store.updated} topic.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StoreUpdatedEvent {
    private UUID storeId;
    private UUID ownerId;
    private String slug;
    private String name;
    private String status;
    private Instant occurredAt;
}
