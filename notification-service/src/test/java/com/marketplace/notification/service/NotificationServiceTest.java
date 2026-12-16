package com.marketplace.notification.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marketplace.common.event.*;
import com.marketplace.notification.client.InternalUserClient;
import com.marketplace.notification.client.StoreClient;
import com.marketplace.notification.client.dto.ApiResponseWrapper;
import com.marketplace.notification.client.dto.InternalUserViewDto;
import com.marketplace.notification.client.dto.StoreViewDto;
import com.marketplace.notification.entity.Notification;
import com.marketplace.notification.repository.NotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private InternalUserClient internalUserClient;

    @Mock
    private StoreClient storeClient;

    @Mock
    private EmailNotificationService emailService;

    @Mock
    private NotificationWebSocketService webSocketService;

    @Spy
    private ObjectMapper objectMapper = new ObjectMapper();

    @InjectMocks
    private NotificationService notificationService;

    private final UUID storeId = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
    private final UUID ownerId = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private final UUID customerId = UUID.fromString("33333333-3333-3333-3333-333333333333");
    private final UUID orderId = UUID.fromString("f0000000-0000-0000-0000-000000000001");

    @BeforeEach
    void setUp() {
        // default save answer; lenient because some paths (duplicate skip, failed
        // store lookup) return before save is ever reached.
        lenient().when(notificationRepository.save(any(Notification.class))).thenAnswer(inv -> {
            Notification n = inv.getArgument(0);
            if (n.getId() == null) {
                n.setId(100L);
            }
            return n;
        });
    }

    @Test
    void notifyOrderCreated_deliversToStoreOwnerAndSendsEmailAndWebSocket() {
        StoreViewDto store = new StoreViewDto();
        store.setId(storeId);
        store.setOwnerId(ownerId);
        ApiResponseWrapper<StoreViewDto> storeResp = new ApiResponseWrapper<>();
        storeResp.setSuccess(true);
        storeResp.setData(store);
        when(storeClient.getStore(storeId)).thenReturn(storeResp);

        InternalUserViewDto user = InternalUserViewDto.builder()
                .id(ownerId)
                .email("seller1@marketplace.com")
                .active(true)
                .emailVerified(true)
                .build();
        ApiResponseWrapper<InternalUserViewDto> userResp = new ApiResponseWrapper<>();
        userResp.setSuccess(true);
        userResp.setData(user);
        when(internalUserClient.getUser(ownerId)).thenReturn(userResp);

        when(notificationRepository.existsByEventIdAndRecipientIdAndType("evt-1", ownerId, "ORDER_CREATED"))
                .thenReturn(false);

        OrderCreatedEvent event = OrderCreatedEvent.builder()
                .orderId(orderId)
                .customerId(customerId)
                .storeId(storeId)
                .orderNumber("ORD-001")
                .subtotal(new BigDecimal("25.00"))
                .shippingCost(new BigDecimal("4.90"))
                .discount(BigDecimal.ZERO)
                .total(new BigDecimal("29.90"))
                .currency("EUR")
                .items(List.of(OrderCreatedEvent.OrderItemRef.builder()
                        .productId(UUID.randomUUID())
                        .name("Test Product")
                        .quantity(2)
                        .unitPrice(new BigDecimal("12.50"))
                        .build()))
                .occurredAt(Instant.now())
                .build();

        notificationService.notifyOrderCreated("evt-1", event);

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(captor.capture());
        Notification saved = captor.getValue();

        assertThat(saved.getRecipientId()).isEqualTo(ownerId);
        assertThat(saved.getType()).isEqualTo("ORDER_CREATED");
        assertThat(saved.getTitle()).isEqualTo("New order ORD-001");
        assertThat(saved.getBody()).contains("ORD-001").contains("29.90 EUR").contains("2 line item(s)");
        assertThat(saved.getLink()).isEqualTo("/seller/orders/" + orderId);
        assertThat(saved.getEventId()).isEqualTo("evt-1");

        verify(emailService).sendBestEffort(saved, "seller1@marketplace.com");
        verify(webSocketService).push(eq(ownerId), eq(saved));
    }

    @Test
    void notifyOrderCreated_skipsDuplicateEvent() {
        StoreViewDto store = new StoreViewDto();
        store.setId(storeId);
        store.setOwnerId(ownerId);
        ApiResponseWrapper<StoreViewDto> storeResp = new ApiResponseWrapper<>();
        storeResp.setSuccess(true);
        storeResp.setData(store);
        when(storeClient.getStore(storeId)).thenReturn(storeResp);
        when(notificationRepository.existsByEventIdAndRecipientIdAndType("evt-dup", ownerId, "ORDER_CREATED"))
                .thenReturn(true);

        OrderCreatedEvent event = OrderCreatedEvent.builder()
                .orderId(orderId)
                .storeId(storeId)
                .orderNumber("ORD-001")
                .total(new BigDecimal("29.90"))
                .currency("EUR")
                .build();

        notificationService.notifyOrderCreated("evt-dup", event);

        verify(notificationRepository, never()).save(any());
        verify(emailService, never()).sendBestEffort(any(), any());
        verify(webSocketService, never()).push(any(), any());
    }

    @Test
    void notifyOrderCreated_throwsWhenStoreLookupFails() {
        when(storeClient.getStore(storeId)).thenReturn(null);

        OrderCreatedEvent event = OrderCreatedEvent.builder()
                .orderId(orderId)
                .storeId(storeId)
                .total(new BigDecimal("29.90"))
                .currency("EUR")
                .build();

        assertThatThrownBy(() -> notificationService.notifyOrderCreated("evt-err", event))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Store lookup failed for store " + storeId);
    }

    @Test
    void notifyOrderStatusChanged_deliversToCustomer() {
        when(notificationRepository.existsByEventIdAndRecipientIdAndType("evt-status", customerId, "ORDER_STATUS_CHANGED"))
                .thenReturn(false);

        ApiResponseWrapper<InternalUserViewDto> userResp = new ApiResponseWrapper<>();
        userResp.setSuccess(true);
        userResp.setData(InternalUserViewDto.builder().id(customerId).email("customer1@marketplace.com").build());
        when(internalUserClient.getUser(customerId)).thenReturn(userResp);

        OrderStatusChangedEvent event = OrderStatusChangedEvent.builder()
                .orderId(orderId)
                .customerId(customerId)
                .storeId(storeId)
                .orderNumber("ORD-001")
                .fromStatus("PENDING")
                .toStatus("PAID")
                .reason("Bank confirmed")
                .total(new BigDecimal("29.90"))
                .currency("EUR")
                .occurredAt(Instant.now())
                .build();

        notificationService.notifyOrderStatusChanged("evt-status", event);

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(captor.capture());
        Notification saved = captor.getValue();

        assertThat(saved.getRecipientId()).isEqualTo(customerId);
        assertThat(saved.getType()).isEqualTo("ORDER_STATUS_CHANGED");
        assertThat(saved.getTitle()).isEqualTo("Order ORD-001 paid");
        assertThat(saved.getBody()).isEqualTo("Order ORD-001 is now Paid. Reason: Bank confirmed.");
    }

    @Test
    void notifyPaymentCompleted_simulatedWording() {
        StoreViewDto store = new StoreViewDto();
        store.setId(storeId);
        store.setOwnerId(ownerId);
        ApiResponseWrapper<StoreViewDto> storeResp = new ApiResponseWrapper<>();
        storeResp.setSuccess(true);
        storeResp.setData(store);
        when(storeClient.getStore(storeId)).thenReturn(storeResp);

        when(notificationRepository.existsByEventIdAndRecipientIdAndType("evt-pay", ownerId, "PAYMENT_RECEIVED"))
                .thenReturn(false);
        when(internalUserClient.getUser(ownerId)).thenReturn(null);

        PaymentCompletedEvent event = PaymentCompletedEvent.builder()
                .paymentId(UUID.randomUUID())
                .orderId(orderId)
                .customerId(customerId)
                .storeId(storeId)
                .amount(new BigDecimal("29.90"))
                .currency("EUR")
                .method("CARD")
                .simulated(true)
                .providerRef("sim-ref-123")
                .occurredAt(Instant.now())
                .build();

        notificationService.notifyPaymentCompleted("evt-pay", event);

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(captor.capture());
        Notification saved = captor.getValue();

        assertThat(saved.getTitle()).isEqualTo("Simulated payment received (29.90 EUR)");
        assertThat(saved.getBody()).contains("A simulated (demo) payment").contains("This is a demo transaction, not a real bank charge.");
    }

    @Test
    void notifyPaymentFailed_wordings() {
        when(notificationRepository.existsByEventIdAndRecipientIdAndType("evt-pfail", customerId, "PAYMENT_FAILED"))
                .thenReturn(false);
        when(internalUserClient.getUser(customerId)).thenReturn(null);

        PaymentFailedEvent event = PaymentFailedEvent.builder()
                .paymentId(UUID.randomUUID())
                .orderId(orderId)
                .customerId(customerId)
                .amount(new BigDecimal("29.90"))
                .currency("EUR")
                .method("CARD")
                .failureReason("Insufficient funds")
                .occurredAt(Instant.now())
                .build();

        notificationService.notifyPaymentFailed("evt-pfail", event);

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(captor.capture());
        Notification saved = captor.getValue();

        assertThat(saved.getTitle()).isEqualTo("Payment failed");
        assertThat(saved.getBody()).contains("Insufficient funds").contains("Please try again or use another payment method.");
    }

    @Test
    void notifyReviewCreated_flaggedWording() {
        StoreViewDto store = new StoreViewDto();
        store.setId(storeId);
        store.setOwnerId(ownerId);
        ApiResponseWrapper<StoreViewDto> storeResp = new ApiResponseWrapper<>();
        storeResp.setSuccess(true);
        storeResp.setData(store);
        when(storeClient.getStore(storeId)).thenReturn(storeResp);

        when(notificationRepository.existsByEventIdAndRecipientIdAndType("evt-rev", ownerId, "REVIEW_RECEIVED"))
                .thenReturn(false);
        when(internalUserClient.getUser(ownerId)).thenReturn(null);

        ReviewCreatedEvent event = ReviewCreatedEvent.builder()
                .reviewId(UUID.randomUUID())
                .reviewerId(customerId)
                .storeId(storeId)
                .productId(UUID.randomUUID())
                .orderId(orderId)
                .rating(1)
                .title("Terrible")
                .flagged(true)
                .occurredAt(Instant.now())
                .build();

        notificationService.notifyReviewCreated("evt-rev", event);

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(captor.capture());
        Notification saved = captor.getValue();

        assertThat(saved.getTitle()).isEqualTo("New 1/5 review");
        assertThat(saved.getBody()).contains("You received a 1/5 review (Terrible). It was flagged for moderation.");
    }

    @Test
    void notifyMessageSent_summaryFallback() {
        when(notificationRepository.existsByEventIdAndRecipientIdAndType("evt-msg", customerId, "MESSAGE_RECEIVED"))
                .thenReturn(false);
        when(internalUserClient.getUser(customerId)).thenReturn(null);

        MessageSentEvent event = MessageSentEvent.builder()
                .messageId(UUID.randomUUID())
                .conversationId(UUID.randomUUID())
                .senderId(ownerId)
                .receiverId(customerId)
                .orderId(orderId)
                .storeId(storeId)
                .summary(null)
                .occurredAt(Instant.now())
                .build();

        notificationService.notifyMessageSent("evt-msg", event);

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(captor.capture());
        Notification saved = captor.getValue();

        assertThat(saved.getTitle()).isEqualTo("New message");
        assertThat(saved.getBody()).isEqualTo("You received a new message.");
    }
}
