package com.marketplace.payment.service;

import com.marketplace.common.event.BaseEvent;
import com.marketplace.common.event.PaymentCompletedEvent;
import com.marketplace.common.event.PaymentFailedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.UUID;

/**
 * Publishes {@code payment.completed} and {@code payment.failed} events after
 * the surrounding transaction commits, so consumers (order fulfilment,
 * notification fan-out) never observe a payment state that was rolled back.
 *
 * <p>All payments in this build are explicitly simulated demonstration
 * payments; the events carry {@code simulated=true} and must never be
 * presented to users as real bank charges.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentEventPublisher {

    public static final String TOPIC_PAYMENT_COMPLETED = "payment.completed";
    public static final String TOPIC_PAYMENT_FAILED = "payment.failed";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishPaymentCompleted(PaymentCompletedEvent payload) {
        BaseEvent<PaymentCompletedEvent> event =
                BaseEvent.of("payment.completed", "payment-service", payload, payload.getOrderId() != null
                        ? payload.getOrderId().toString() : null);
        sendAfterCommit(payload.getStoreId(), TOPIC_PAYMENT_COMPLETED, event);
    }

    public void publishPaymentFailed(PaymentFailedEvent payload) {
        BaseEvent<PaymentFailedEvent> event =
                BaseEvent.of("payment.failed", "payment-service", payload);
        sendAfterCommit(payload.getCustomerId(), TOPIC_PAYMENT_FAILED, event);
    }

    private void sendAfterCommit(UUID key, String topic, Object event) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    doSend(key, topic, event);
                }
            });
        } else {
            doSend(key, topic, event);
        }
    }

    private void doSend(UUID key, String topic, Object event) {
        try {
            kafkaTemplate.send(topic, key == null ? null : key.toString(), event);
            log.info("Published {} (key: {})", topic, key);
        } catch (RuntimeException e) {
            log.error("Failed to publish to topic {} for key {}: {}", topic, key, e.getMessage(), e);
        }
    }
}
