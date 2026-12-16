package com.marketplace.notification.service;

import com.marketplace.notification.dto.NotificationDto;
import com.marketplace.notification.entity.Notification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Real-time fan-out: when a new notification row is persisted it is pushed
 * to {@code /topic/notifications/{userId}} so an open tab updates
 * instantly. Pushing is best-effort — a client that is not connected is
 * not a delivery failure, the row is already in the database and can be
 * fetched through the REST API.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationWebSocketService {

    private final SimpMessagingTemplate messagingTemplate;

    public void push(UUID userId, Notification notification) {
        NotificationDto dto = NotificationDto.from(notification);
        try {
            messagingTemplate.convertAndSend("/topic/notifications/" + userId, dto);
        } catch (RuntimeException e) {
            log.warn("WebSocket fan-out of notification {} to {} failed: {}",
                    notification.getId(), userId, e.getMessage());
        }
    }
}
