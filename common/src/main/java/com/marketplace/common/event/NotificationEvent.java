package com.marketplace.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Payload carried inside {@code BaseEvent.data} on internal notification topics.
 * Used by the notification service when it fans a domain event out to a
 * recipient's in-app + email channels.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationEvent {
    private UUID notificationId;
    private UUID recipientId;
    private String type;
    private String title;
    private String body;
    private String link;
    private UUID relatedOrderId;
    private UUID relatedStoreId;
    private Map<String, String> attributes;
    private boolean email;
    private Instant occurredAt;
}
