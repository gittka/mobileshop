package com.marketplace.order.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marketplace.common.event.BaseEvent;
import com.marketplace.common.event.PaymentCompletedEvent;
import com.marketplace.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

/**
 * Advances an order to the paid state when a payment completes.
 *
 * <p>On every {@code payment.completed} event the corresponding order is moved
 * from {@code PENDING} to {@code PAID} idempotently (see
 * {@link OrderService#markAsPaid}). Manual acknowledgment so a failed
 * transition is redelivered; a re-delivered record is safe because
 * {@code markAsPaid} is a no-op once the order is no longer pending.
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

    private final OrderService orderService;
    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = "payment.completed",
            groupId = "${spring.application.name}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void onPaymentCompleted(BaseEvent<PaymentCompletedEvent> event, Acknowledgment ack) {
        PaymentCompletedEvent payload = normalize(event.getData());
        if (payload == null || payload.getOrderId() == null) {
            log.debug("Ignoring malformed payment.completed event {}", event.getEventId());
            ack.acknowledge();
            return;
        }
        try {
            boolean advanced = orderService.markAsPaid(payload.getOrderId());
            if (advanced) {
                log.info("Order {} marked as paid from payment.completed (simulated={})",
                        payload.getOrderId(), payload.isSimulated());
            }
            ack.acknowledge();
        } catch (RuntimeException e) {
            log.error("Failed to mark order {} as paid: {}", payload.getOrderId(), e.getMessage(), e);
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
