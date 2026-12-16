package com.marketplace.review.service;

import com.marketplace.common.event.BaseEvent;
import com.marketplace.common.event.ReviewApprovedEvent;
import com.marketplace.common.event.ReviewCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.UUID;

/**
 * Publishes {@code review.created} and {@code review.approved} events after
 * the surrounding transaction commits, so consumers (store rating recompute,
 * notifications) never observe a review that was rolled back.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ReviewEventPublisher {

    public static final String TOPIC_REVIEW_CREATED = "review.created";
    public static final String TOPIC_REVIEW_APPROVED = "review.approved";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishReviewCreated(ReviewCreatedEvent payload) {
        BaseEvent<ReviewCreatedEvent> event =
                BaseEvent.of("review.created", "review-service", payload, payload.getOrderId() != null
                        ? payload.getOrderId().toString() : null);
        sendAfterCommit(payload.getStoreId(), TOPIC_REVIEW_CREATED, event);
    }

    public void publishReviewApproved(ReviewApprovedEvent payload) {
        BaseEvent<ReviewApprovedEvent> event =
                BaseEvent.of("review.approved", "review-service", payload);
        sendAfterCommit(payload.getStoreId(), TOPIC_REVIEW_APPROVED, event);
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
            log.info("Published {} to topic {} keyed by store {}", topic, topic, key);
        } catch (RuntimeException e) {
            log.error("Failed to publish to topic {} for store {}: {}", topic, key, e.getMessage(), e);
        }
    }
}
