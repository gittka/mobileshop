package com.marketplace.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Payload carried inside {@code BaseEvent.data} on the {@code review.approved} topic.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewApprovedEvent {
    private UUID reviewId;
    private UUID reviewerId;
    private UUID storeId;
    private UUID productId;
    private int rating;
    private Instant occurredAt;
}
