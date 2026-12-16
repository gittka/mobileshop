package com.marketplace.store.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marketplace.common.event.BaseEvent;
import com.marketplace.common.event.PaymentCompletedEvent;
import com.marketplace.store.service.StoreService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

/**
 * Keeps the store's denormalized {@code totalSales} counter consistent with paid
 * orders. On every {@code payment.completed} event the owning store's counter is
 * bumped by one. Manual acknowledgment so a failed update is redelivered.
 *
 * <p>{@code totalSales} counts sold orders (the basis of the "top selling stores"
 * ranking), not item units. It is a best-effort denormalized counter: a rare
 * at-most-once redelivery after a successful commit could in principle double
 * count a single order, which is acceptable for a ranking counter and not a
 * correctness or security concern. (An exact recomputation pass could replace
 * this increment later if strict accuracy becomes required.)
 *
 * <p>Because the shared consumer config disables JSON type headers, the
 * {@code BaseEvent.data} field may arrive as a generic map; the payload is
 * therefore normalized through Jackson before use.
 */
@Slf4j
@Component
@EnableKafka
@RequiredArgsConstructor
public class PaymentEventConsumer {

    private final StoreService storeService;
    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = "payment.completed",
            groupId = "${spring.application.name}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void onPaymentCompleted(BaseEvent<PaymentCompletedEvent> event, Acknowledgment ack) {
        PaymentCompletedEvent payload = normalize(event.getData());
        if (payload == null || payload.getStoreId() == null) {
            log.debug("Ignoring malformed payment.completed event {}", event.getEventId());
            ack.acknowledge();
            return;
        }
        try {
            storeService.incrementTotalSales(payload.getStoreId());
            log.info("Store {} sales counter bumped from payment.completed (order {})",
                    payload.getStoreId(), payload.getOrderId());
            ack.acknowledge();
        } catch (RuntimeException e) {
            log.error("Failed to bump sales counter for store {}: {}",
                    payload.getStoreId(), e.getMessage(), e);
            // Do not acknowledge: the record will be redelivered.
        }
    }

    private PaymentCompletedEvent normalize(Object data) {
        if (data == null) {
            return null;
        }
        if (data instanceof PaymentCompletedEvent typed) {
            return typed;
        }
        return objectMapper.convertValue(data, PaymentCompletedEvent.class);
    }
}
