package com.marketplace.notification.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marketplace.common.event.BaseEvent;
import com.marketplace.common.event.MessageSentEvent;
import com.marketplace.common.event.OrderCreatedEvent;
import com.marketplace.common.event.OrderStatusChangedEvent;
import com.marketplace.common.event.PaymentCompletedEvent;
import com.marketplace.common.event.PaymentFailedEvent;
import com.marketplace.common.event.ReviewCreatedEvent;
import com.marketplace.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Translates marketplace domain events into in-app notifications (plus a
 * best-effort e-mail) for the affected recipients.
 *
 * <p>Recipients per topic:
 * <ul>
 *   <li>{@code order.created} — the store owner (a new order needs handling)</li>
 *   <li>{@code order.status.changed} — the customer (their order moved)</li>
 *   <li>{@code payment.completed} — the store owner (sales notification; a
 *       simulated payment is always worded as simulated)</li>
 *   <li>{@code payment.failed} — the customer (they must try another method)</li>
 *   <li>{@code review.created} — the store owner (new review on their store)</li>
 *   <li>{@code message.sent} — the receiver of the chat message</li>
 * </ul>
 *
 * <p>Manual acknowledgment: a failed delivery is NOT acked so Kafka
 * redelivers the record; {@link NotificationService} dedups by
 * {@code (event_id, recipient_id, type)} before inserting. Because the
 * shared consumer config disables JSON type headers, payloads may arrive
 * as generic maps and are normalized through Jackson first.
 */
@Slf4j
@Component
@EnableKafka
@RequiredArgsConstructor
public class NotificationEventConsumer {

    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = "order.created",
            groupId = "${spring.application.name}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void onOrderCreated(BaseEvent<OrderCreatedEvent> event, Acknowledgment ack) {
        OrderCreatedEvent payload = normalize(event.getData(), OrderCreatedEvent.class);
        if (payload == null || payload.getStoreId() == null) {
            log.debug("Ignoring malformed order.created event {}", event.getEventId());
            ack.acknowledge();
            return;
        }
        try {
            notificationService.notifyOrderCreated(event.getEventId(), payload);
            ack.acknowledge();
        } catch (RuntimeException e) {
            log.error("Failed to create notification for order.created {}: {}",
                    payload.getOrderId(), e.getMessage(), e);
            // Do not acknowledge: the record will be redelivered (deduped on replay).
        }
    }

    @KafkaListener(
            topics = "order.status.changed",
            groupId = "${spring.application.name}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void onOrderStatusChanged(BaseEvent<OrderStatusChangedEvent> event, Acknowledgment ack) {
        OrderStatusChangedEvent payload = normalize(event.getData(), OrderStatusChangedEvent.class);
        if (payload == null || payload.getCustomerId() == null || payload.getToStatus() == null) {
            log.debug("Ignoring malformed order.status.changed event {}", event.getEventId());
            ack.acknowledge();
            return;
        }
        try {
            notificationService.notifyOrderStatusChanged(event.getEventId(), payload);
            ack.acknowledge();
        } catch (RuntimeException e) {
            log.error("Failed to create notification for order.status.changed {}: {}",
                    payload.getOrderId(), e.getMessage(), e);
        }
    }

    @KafkaListener(
            topics = "payment.completed",
            groupId = "${spring.application.name}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void onPaymentCompleted(BaseEvent<PaymentCompletedEvent> event, Acknowledgment ack) {
        PaymentCompletedEvent payload = normalize(event.getData(), PaymentCompletedEvent.class);
        if (payload == null || payload.getStoreId() == null) {
            log.debug("Ignoring malformed payment.completed event {}", event.getEventId());
            ack.acknowledge();
            return;
        }
        try {
            notificationService.notifyPaymentCompleted(event.getEventId(), payload);
            ack.acknowledge();
        } catch (RuntimeException e) {
            log.error("Failed to create notification for payment.completed {}: {}",
                    payload.getOrderId(), e.getMessage(), e);
        }
    }

    @KafkaListener(
            topics = "payment.failed",
            groupId = "${spring.application.name}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void onPaymentFailed(BaseEvent<PaymentFailedEvent> event, Acknowledgment ack) {
        PaymentFailedEvent payload = normalize(event.getData(), PaymentFailedEvent.class);
        if (payload == null || payload.getCustomerId() == null) {
            log.debug("Ignoring malformed payment.failed event {}", event.getEventId());
            ack.acknowledge();
            return;
        }
        try {
            notificationService.notifyPaymentFailed(event.getEventId(), payload);
            ack.acknowledge();
        } catch (RuntimeException e) {
            log.error("Failed to create notification for payment.failed {}: {}",
                    payload.getOrderId(), e.getMessage(), e);
        }
    }

    @KafkaListener(
            topics = "review.created",
            groupId = "${spring.application.name}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void onReviewCreated(BaseEvent<ReviewCreatedEvent> event, Acknowledgment ack) {
        ReviewCreatedEvent payload = normalize(event.getData(), ReviewCreatedEvent.class);
        if (payload == null || payload.getStoreId() == null) {
            log.debug("Ignoring malformed review.created event {}", event.getEventId());
            ack.acknowledge();
            return;
        }
        try {
            notificationService.notifyReviewCreated(event.getEventId(), payload);
            ack.acknowledge();
        } catch (RuntimeException e) {
            log.error("Failed to create notification for review.created {}: {}",
                    payload.getReviewId(), e.getMessage(), e);
        }
    }

    @KafkaListener(
            topics = "message.sent",
            groupId = "${spring.application.name}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void onMessageSent(BaseEvent<MessageSentEvent> event, Acknowledgment ack) {
        MessageSentEvent payload = normalize(event.getData(), MessageSentEvent.class);
        if (payload == null || payload.getReceiverId() == null) {
            log.debug("Ignoring malformed message.sent event {}", event.getEventId());
            ack.acknowledge();
            return;
        }
        try {
            notificationService.notifyMessageSent(event.getEventId(), payload);
            ack.acknowledge();
        } catch (RuntimeException e) {
            log.error("Failed to create notification for message.sent {}: {}",
                    payload.getMessageId(), e.getMessage(), e);
        }
    }

    private <T> T normalize(Object data, Class<T> type) {
        if (data == null) {
            return null;
        }
        if (type.isInstance(data)) {
            return type.cast(data);
        }
        return objectMapper.convertValue(data, type);
    }
}
