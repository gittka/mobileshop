package com.marketplace.notification.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marketplace.common.event.MessageSentEvent;
import com.marketplace.common.event.OrderCreatedEvent;
import com.marketplace.common.event.OrderStatusChangedEvent;
import com.marketplace.common.event.PaymentCompletedEvent;
import com.marketplace.common.event.PaymentFailedEvent;
import com.marketplace.common.event.ReviewCreatedEvent;
import com.marketplace.notification.client.InternalUserClient;
import com.marketplace.notification.client.StoreClient;
import com.marketplace.notification.client.dto.ApiResponseWrapper;
import com.marketplace.notification.client.dto.InternalUserViewDto;
import com.marketplace.notification.client.dto.StoreViewDto;
import com.marketplace.notification.entity.Notification;
import com.marketplace.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Turns domain events into in-app notification rows plus best-effort
 * e-mail and WebSocket fan-out.
 *
 * <p>Recipient rules: seller-side events are addressed to the store owner
 * (resolved through the public store lookup, so no cross-service user
 * context is ever trusted); customer-side events are addressed to the
 * customer id carried in the event. A notification row is only ever
 * created for a recipient — the event sender gets none.
 *
 * <p>Idempotency: delivery is guarded by the
 * {@code (event_id, recipient_id, type)} uniqueness constraint, so a
 * redelivered Kafka record is a no-op. Transient failures therefore surface
 * as redeliveries rather than lost or duplicated notifications.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final InternalUserClient internalUserClient;
    private final StoreClient storeClient;
    private final EmailNotificationService emailService;
    private final NotificationWebSocketService webSocketService;
    private final ObjectMapper objectMapper;

    /** Seller-side: the store owner is informed of a new order to handle. */
    public void notifyOrderCreated(String eventId, OrderCreatedEvent payload) {
        UUID recipient = resolveStoreOwner(payload.getStoreId());
        String orderNumber = orderNumber(payload.getOrderNumber(), payload.getOrderId());
        Map<String, Object> attrs = attrs(
                "orderNumber", orderNumber,
                "total", payload.getTotal(),
                "currency", payload.getCurrency(),
                "items", itemCount(payload.getItems()));
        deliver(eventId, recipient, "ORDER_CREATED",
                "New order " + orderNumber,
                "You received a new order " + orderNumber + " for "
                        + amount(payload.getTotal(), payload.getCurrency())
                        + ". " + itemCount(payload.getItems()) + " line item(s) to fulfil.",
                "/seller/orders/" + payload.getOrderId(),
                payload.getOrderId(), payload.getStoreId(), attrs);
    }

    /** Customer-side: the customer follows their order through the pipeline. */
    public void notifyOrderStatusChanged(String eventId, OrderStatusChangedEvent payload) {
        String orderNumber = orderNumber(payload.getOrderNumber(), payload.getOrderId());
        Map<String, Object> attrs = attrs(
                "orderNumber", orderNumber,
                "toStatus", payload.getToStatus(),
                "reason", payload.getReason(),
                "total", payload.getTotal(),
                "currency", payload.getCurrency());
        String body = "Order " + orderNumber + " is now " + humanize(payload.getToStatus()) + ".";
        if (payload.getReason() != null && !payload.getReason().isBlank()) {
            body += " Reason: " + payload.getReason() + ".";
        }
        deliver(eventId, payload.getCustomerId(), "ORDER_STATUS_CHANGED",
                "Order " + orderNumber + " " + humanize(payload.getToStatus()).toLowerCase(),
                body,
                "/orders/" + payload.getOrderId(),
                payload.getOrderId(), payload.getStoreId(), attrs);
    }

    /**
     * Seller-side: sales notification. Simulated payments are always
     * worded as demo transactions — never as real bank charges.
     */
    public void notifyPaymentCompleted(String eventId, PaymentCompletedEvent payload) {
        UUID recipient = resolveStoreOwner(payload.getStoreId());
        Map<String, Object> attrs = attrs(
                "orderId", payload.getOrderId(),
                "amount", payload.getAmount(),
                "currency", payload.getCurrency(),
                "method", payload.getMethod(),
                "simulated", payload.isSimulated(),
                "providerRef", payload.getProviderRef());
        String amountText = amount(payload.getAmount(), payload.getCurrency());
        String title;
        String body;
        if (payload.isSimulated()) {
            title = "Simulated payment received (" + amountText + ")";
            body = "A simulated (demo) payment of " + amountText
                    + " was recorded for order " + payload.getOrderId()
                    + ". This is a demo transaction, not a real bank charge.";
        } else {
            title = "Payment received (" + amountText + ")";
            body = "Payment of " + amountText + " for order " + payload.getOrderId()
                    + " completed via " + nz(payload.getMethod()) + ".";
        }
        deliver(eventId, recipient, "PAYMENT_RECEIVED", title, body,
                "/seller/orders/" + payload.getOrderId(),
                payload.getOrderId(), payload.getStoreId(), attrs);
    }

    /** Customer-side: the customer must retry with another method. */
    public void notifyPaymentFailed(String eventId, PaymentFailedEvent payload) {
        Map<String, Object> attrs = attrs(
                "orderId", payload.getOrderId(),
                "amount", payload.getAmount(),
                "currency", payload.getCurrency(),
                "method", payload.getMethod(),
                "failureReason", payload.getFailureReason());
        deliver(eventId, payload.getCustomerId(), "PAYMENT_FAILED",
                "Payment failed",
                "The payment of " + amount(payload.getAmount(), payload.getCurrency())
                        + " for order " + payload.getOrderId()
                        + " could not be completed."
                        + (payload.getFailureReason() == null ? "" : " Reason: " + payload.getFailureReason() + ".")
                        + " Please try again or use another payment method.",
                "/orders/" + payload.getOrderId(),
                payload.getOrderId(), null, attrs);
    }

    /** Seller-side: the store owner gets each new review of their store. */
    public void notifyReviewCreated(String eventId, ReviewCreatedEvent payload) {
        UUID recipient = resolveStoreOwner(payload.getStoreId());
        Map<String, Object> attrs = attrs(
                "reviewId", payload.getReviewId(),
                "productId", payload.getProductId(),
                "rating", payload.getRating(),
                "title", payload.getTitle(),
                "flagged", payload.isFlagged());
        StringBuilder body = new StringBuilder()
                .append("You received a ").append(payload.getRating()).append("/5 review");
        if (payload.getTitle() != null && !payload.getTitle().isBlank()) {
            body.append(" (").append(payload.getTitle()).append(")");
        }
        body.append(".");
        if (payload.isFlagged()) {
            body.append(" It was flagged for moderation.");
        }
        deliver(eventId, recipient, "REVIEW_RECEIVED",
                "New " + payload.getRating() + "/5 review",
                body.toString(),
                "/seller/reviews",
                payload.getOrderId(), payload.getStoreId(), attrs);
    }

    /** The receiver of a chat message is woken up in real time. */
    public void notifyMessageSent(String eventId, MessageSentEvent payload) {
        Map<String, Object> attrs = attrs(
                "conversationId", payload.getConversationId(),
                "orderId", payload.getOrderId(),
                "summary", payload.getSummary());
        deliver(eventId, payload.getReceiverId(), "MESSAGE_RECEIVED",
                "New message",
                payload.getSummary() == null || payload.getSummary().isBlank()
                        ? "You received a new message."
                        : payload.getSummary(),
                "/conversations/" + payload.getConversationId(),
                payload.getOrderId(), payload.getStoreId(), attrs);
    }

    // ------------------------------------------------------------------
    // Delivery plumbing
    // ------------------------------------------------------------------

    private void deliver(String eventId, UUID recipientId, String type, String title, String body,
                         String link, UUID relatedOrderId, UUID relatedStoreId, Map<String, Object> attrs) {
        if (recipientId == null) {
            log.warn("No resolvable recipient for {} event {}; skipping", type, eventId);
            return;
        }
        if (notificationRepository.existsByEventIdAndRecipientIdAndType(eventId, recipientId, type)) {
            log.info("Skipping duplicate notification for event {} ({}) delivered to {}",
                    eventId, type, recipientId);
            return;
        }
        Notification notification = notificationRepository.save(Notification.builder()
                .recipientId(recipientId)
                .type(type)
                .title(truncate(title, 200))
                .body(body)
                .link(link)
                .relatedOrderId(relatedOrderId)
                .relatedStoreId(relatedStoreId)
                .attributes(toJson(attrs))
                .eventId(eventId)
                .build());
        log.debug("Notification {} persisted for recipient {}", notification.getId(), recipientId);

        // Best-effort e-mail: a missing or failing channel must never block
        // the in-app notification, and a redelivered event stays a no-op
        // thanks to the dedup guard above.
        String email = resolveEmail(recipientId);
        if (email != null && !email.isBlank()) {
            emailService.sendBestEffort(notification, email);
        }
        webSocketService.push(recipientId, notification);
    }

    /**
     * Resolves the owner of a store through the public store lookup.
     * Throws on failure so the consumer record is redelivered; the store
     * lookup never trusts any user context from the event.
     */
    private UUID resolveStoreOwner(UUID storeId) {
        if (storeId == null) {
            return null;
        }
        ApiResponseWrapper<StoreViewDto> response = storeClient.getStore(storeId);
        if (response == null || !response.isSuccess() || response.getData() == null
                || response.getData().getOwnerId() == null) {
            throw new IllegalStateException("Store lookup failed for store " + storeId);
        }
        return response.getData().getOwnerId();
    }

    private String resolveEmail(UUID userId) {
        try {
            ApiResponseWrapper<InternalUserViewDto> response = internalUserClient.getUser(userId);
            if (response != null && response.isSuccess() && response.getData() != null) {
                return response.getData().getEmail();
            }
            return null;
        } catch (RuntimeException e) {
            log.warn("Could not resolve e-mail for user {}: {}", userId, e.getMessage());
            return null;
        }
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private static Map<String, Object> attrs(Object... kv) {
        Map<String, Object> map = new HashMap<>();
        for (int i = 0; i + 1 < kv.length; i += 2) {
            map.put(String.valueOf(kv[i]), kv[i + 1]);
        }
        return map;
    }

    private String toJson(Map<String, Object> attrs) {
        if (attrs == null || attrs.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(attrs);
        } catch (Exception e) {
            log.warn("Could not serialize notification attributes: {}", e.getMessage());
            return null;
        }
    }

    private static int itemCount(java.util.List<OrderCreatedEvent.OrderItemRef> items) {
        int count = 0;
        if (items != null) {
            for (OrderCreatedEvent.OrderItemRef item : items) {
                count += Math.max(item.getQuantity(), 0);
            }
        }
        return count;
    }

    private static String amount(BigDecimal amount, String currency) {
        if (amount == null) {
            return "an unspecified amount";
        }
        return amount.toPlainString() + (currency == null || currency.isBlank() ? "" : " " + currency);
    }

    private static String orderNumber(String orderNumber, UUID orderId) {
        return orderNumber == null || orderNumber.isBlank() ? String.valueOf(orderId) : orderNumber;
    }

    private static String humanize(String status) {
        if (status == null) {
            return "updated";
        }
        String cleaned = status.toLowerCase().replace('_', ' ');
        return cleaned.isEmpty() ? "updated" : Character.toUpperCase(cleaned.charAt(0)) + cleaned.substring(1);
    }

    private static String nz(String value) {
        return value == null || value.isBlank() ? "an unknown method" : value;
    }

    private static String truncate(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength);
    }
}
