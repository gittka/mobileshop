package com.marketplace.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Payload carried inside {@code BaseEvent.data} on the {@code message.sent} topic.
 * Consumed by the notification service to raise a "new message" reminder.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageSentEvent {
    private UUID messageId;
    private UUID conversationId;
    private UUID senderId;
    private UUID receiverId;
    private UUID orderId;
    private UUID storeId;
    private String summary;
    private Instant occurredAt;
}
