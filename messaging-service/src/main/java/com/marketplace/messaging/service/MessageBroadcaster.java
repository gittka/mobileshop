package com.marketplace.messaging.service;

import com.marketplace.messaging.dto.MessageDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

/**
 * Pushes new messages to subscribers of {@code /topic/conversations/{id}} so
 * open chats update in real time. The socket channel is a fan-out transport:
 * messages are still created through the authenticated REST API, and this
 * broadcast is best-effort — a delivery failure never fails the request.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MessageBroadcaster {

    private final SimpMessagingTemplate messagingTemplate;

    public void broadcast(MessageDto message, String senderType, String content) {
        try {
            messagingTemplate.convertAndSend(
                    "/topic/conversations/" + message.getConversationId(),
                    MessageDto.builder()
                            .id(message.getId())
                            .conversationId(message.getConversationId())
                            .senderId(message.getSenderId())
                            .senderType(senderType)
                            .content(content)
                            .isRead(false)
                            .createdAt(message.getCreatedAt())
                            .build());
        } catch (RuntimeException e) {
            log.warn("Could not broadcast message {} to WebSocket subscribers: {}",
                    message.getId(), e.getMessage());
        }
    }
}
