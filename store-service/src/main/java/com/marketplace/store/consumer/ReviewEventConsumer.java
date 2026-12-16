package com.marketplace.store.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marketplace.common.event.BaseEvent;
import com.marketplace.common.event.ReviewCreatedEvent;
import com.marketplace.store.client.ReviewClient;
import com.marketplace.store.client.dto.ApiResponseWrapper;
import com.marketplace.store.client.dto.ReviewStatsViewDto;
import com.marketplace.store.service.StoreService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Keeps the store's denormalized rating consistent with the review service.
 * On every {@code review.created} event the store's {@code ratingAverage} /
 * {@code ratingCount} are refreshed from the authoritative aggregate in the
 * review service. Manual acknowledgment so a failed refresh is redelivered.
 *
 * <p>Because the shared consumer config disables JSON type headers, the
 * {@code BaseEvent.data} field may arrive as a generic map; the payload is
 * therefore normalized through Jackson before use.
 */
@Slf4j
@Component
@EnableKafka
@RequiredArgsConstructor
public class ReviewEventConsumer {

    private final ReviewClient reviewClient;
    private final StoreService storeService;
    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = "review.created",
            groupId = "${spring.application.name}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void onReviewCreated(BaseEvent<ReviewCreatedEvent> event, Acknowledgment ack) {
        ReviewCreatedEvent payload = normalize(event.getData());
        if (payload == null || payload.getStoreId() == null) {
            log.debug("Ignoring malformed review.created event {}", event.getEventId());
            ack.acknowledge();
            return;
        }
        try {
            refreshStoreRating(payload.getStoreId());
            ack.acknowledge();
        } catch (RuntimeException e) {
            log.error("Failed to refresh store rating for store {}: {}", payload.getStoreId(), e.getMessage(), e);
            // Do not acknowledge: the record will be redelivered.
        }
    }

    private ReviewCreatedEvent normalize(Object data) {
        if (data == null) {
            return null;
        }
        if (data instanceof ReviewCreatedEvent typed) {
            return typed;
        }
        return objectMapper.convertValue(data, ReviewCreatedEvent.class);
    }

    private void refreshStoreRating(java.util.UUID storeId) {
        ApiResponseWrapper<ReviewStatsViewDto> response = reviewClient.getStoreStats(storeId);
        if (response == null || !response.isSuccess() || response.getData() == null) {
            throw new IllegalStateException("Review service returned no stats for store " + storeId);
        }
        ReviewStatsViewDto stats = response.getData();
        BigDecimal average = stats.getAverageRating() == null ? BigDecimal.ZERO : stats.getAverageRating();
        storeService.updateRating(storeId, average.doubleValue(), (int) stats.getReviewCount());
        log.info("Store {} rating refreshed: {} ({} reviews)", storeId, average, stats.getReviewCount());
    }
}
