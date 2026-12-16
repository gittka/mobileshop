package com.marketplace.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Payload carried inside {@code BaseEvent.data} on the {@code review.created} topic.
 * Consumed by the store, notification and admin services.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewCreatedEvent {
    private UUID reviewId;
    private UUID reviewerId;
    private UUID storeId;
    private UUID productId;
    private UUID orderId;
    private int rating;
    private String title;
    private boolean flagged;
    private Instant occurredAt;
}
