package com.marketplace.order.service;

import com.marketplace.common.event.BaseEvent;
import com.marketplace.common.event.OrderCreatedEvent;
import com.marketplace.common.event.OrderStatusChangedEvent;
import com.marketplace.order.dto.OrderItemDto;
import com.marketplace.order.entity.Order;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Publishes order domain events to Kafka.
 *
 * <p>Events are emitted only after the surrounding transaction has committed,
 * so consumers never observe an order that was later rolled back.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventPublisher {

    public static final String TOPIC_ORDER_CREATED = "order.created";
    public static final String TOPIC_ORDER_STATUS_CHANGED = "order.status.changed";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishOrderCreated(Order order, List<OrderItemDto> items) {
        OrderCreatedEvent payload = OrderCreatedEvent.builder()
                .orderId(order.getId())
                .customerId(order.getCustomerId())
                .storeId(order.getStoreId())
                .subtotal(order.getTotalAmount())
                .total(order.getTotalAmount())
                .currency(order.getCurrency())
                .items(items == null ? List.of() : items.stream().map(i ->
                        OrderCreatedEvent.OrderItemRef.builder()
                                .productId(i.getProductId())
                                .variantId(i.getVariantId())
                                .sku(i.getSku())
                                .name(i.getProductName())
                                .quantity(i.getQuantity())
                                .unitPrice(i.getPriceAtPurchase())
                                .build())
                        .collect(Collectors.toList()))
                .occurredAt(order.getCreatedAt())
                .build();

        publishAfterCommit(order.getId(), TOPIC_ORDER_CREATED, "order.created", "order-service", payload);
    }

    public void publishStatusChanged(Order order, String fromStatus, String toStatus) {
        OrderStatusChangedEvent payload = OrderStatusChangedEvent.builder()
                .orderId(order.getId())
                .customerId(order.getCustomerId())
                .storeId(order.getStoreId())
                .fromStatus(fromStatus)
                .toStatus(toStatus)
                .occurredAt(order.getUpdatedAt())
                .build();

        publishAfterCommit(order.getId(), TOPIC_ORDER_STATUS_CHANGED, "order.status.changed", "order-service", payload);
    }

    private <T> void publishAfterCommit(UUID key, String topic, String type, String source, T data) {
        BaseEvent<T> event = BaseEvent.of(type, source, data, key.toString());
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
            kafkaTemplate.send(topic, key.toString(), event);
            log.info("Published event {} to topic {} keyed by {}",
                    event.getClass().getSimpleName(), topic, key);
        } catch (RuntimeException e) {
            // Log and do not fail the request; a dead-letter/compensation path can
            // pick up missed events later. Ordering remains correct per order id.
            log.error("Failed to publish event to topic {} for key {}: {}", topic, key, e.getMessage(), e);
        }
    }
}
