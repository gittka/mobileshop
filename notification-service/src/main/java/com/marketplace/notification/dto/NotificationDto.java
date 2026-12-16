package com.marketplace.notification.dto;

import com.marketplace.notification.entity.Notification;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Read view of a notification, returned by the REST API and pushed to
 * {@code /topic/notifications/{userId}}. The {@code attributes} payload is
 * exposed as a generic map for easy client consumption.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class NotificationDto {

    private Long id;
    private String type;
    private String title;
    private String body;
    private String link;
    private UUID relatedOrderId;
    private UUID relatedStoreId;
    private Map<String, Object> attributes;
    private boolean read;
    private Instant readAt;
    private Instant createdAt;

    public static NotificationDto from(Notification entity) {
        if (entity == null) {
            return null;
        }
        return NotificationDto.builder()
                .id(entity.getId())
                .type(entity.getType())
                .title(entity.getTitle())
                .body(entity.getBody())
                .link(entity.getLink())
                .relatedOrderId(entity.getRelatedOrderId())
                .relatedStoreId(entity.getRelatedStoreId())
                .attributes(parseAttributes(entity.getAttributes()))
                .read(entity.isRead())
                .readAt(entity.getReadAt())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    private static Map<String, Object> parseAttributes(String json) {
        if (json == null || json.isBlank()) {
            return Map.of();
        }
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            return mapper.readValue(json, Map.class);
        } catch (Exception e) {
            // Malformed attribute JSON must never break the notification feed.
            return Map.of("raw", json);
        }
    }
}
