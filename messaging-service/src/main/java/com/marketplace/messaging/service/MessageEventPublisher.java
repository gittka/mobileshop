package com.marketplace.messaging.service;

import com.marketplace.common.event.BaseEvent;
import com.marketplace.common.event.MessageSentEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.UUID;

/**
 * Publishes {@code message.sent} events to Kafka after the surrounding
 * transaction commits, so the notification service never sees a message
 * that was rolled back.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MessageEventPublisher {

    public static final String TOPIC_MESSAGE_SENT = "message.sent";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishMessageSent(MessageSentEvent payload) {
        UUID key = payload.getConversationId();
        BaseEvent<MessageSentEvent> event = BaseEvent.of("message.sent", "messaging-service", payload, key.toString());
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    doSend(key, event);
                }
            });
        } else {
            doSend(key, event);
        }
    }

    private void doSend(UUID key, Object event) {
        try {
            kafkaTemplate.send(TOPIC_MESSAGE_SENT, key.toString(), event);
            log.info("Published message.sent to topic {} keyed by conversation {}", TOPIC_MESSAGE_SENT, key);
        } catch (RuntimeException e) {
            // Do not fail the send request; a dead-letter/compensation path can
            // recover missed events later.
            log.error("Failed to publish message.sent to topic {} for conversation {}: {}",
                    TOPIC_MESSAGE_SENT, key, e.getMessage(), e);
        }
    }
}
