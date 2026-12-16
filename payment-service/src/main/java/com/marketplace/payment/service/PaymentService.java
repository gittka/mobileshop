package com.marketplace.payment.service;

import com.marketplace.common.event.PaymentCompletedEvent;
import com.marketplace.common.event.PaymentFailedEvent;
import com.marketplace.common.exception.BusinessRuleViolationException;
import com.marketplace.common.exception.ForbiddenException;
import com.marketplace.common.exception.ResourceNotFoundException;
import com.marketplace.common.security.JwtUserDetails;
import com.marketplace.payment.client.OrderClient;
import com.marketplace.payment.client.dto.ApiResponseWrapper;
import com.marketplace.payment.client.dto.OrderViewDto;
import com.marketplace.payment.dto.CreatePaymentRequest;
import com.marketplace.payment.dto.OrderPaymentDto;
import com.marketplace.payment.dto.PaymentDto;
import com.marketplace.payment.entity.OrderPayment;
import com.marketplace.payment.entity.Payment;
import com.marketplace.payment.repository.OrderPaymentRepository;
import com.marketplace.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Payment service.
 *
 * <p>Security rules honored here:
 * <ul>
 *   <li>Payment amounts are NEVER trusted from the client. Every referenced
 *       order is re-fetched from the order service and the payment total is
 *       recomputed from those authoritative order totals.</li>
 *   <li>Only the owning customer (or an administrator) may read, complete or
 *       cancel a payment; every payment carries a {@code customerId} and the
 *       service layer enforces the check — not just the HTTP layer.</li>
 *   <li>Completion in this build is an explicitly labelled demonstration
 *       path ({@code simulate*}): it never claims to be a real bank charge,
 *       and events it emits carry {@code simulated=true}.</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderPaymentRepository orderPaymentRepository;
    private final OrderClient orderClient;
    private final PaymentEventPublisher eventPublisher;

    @Transactional
    public PaymentDto createPayment(JwtUserDetails caller, CreatePaymentRequest request) {
        if (caller.getUserId() == null) {
            throw new ForbiddenException("Authenticated user has no customer identity");
        }
        UUID customerId = caller.getUserId();

        // Recompute the amount server-side from the order service's reference
        // data; the amount supplied by the client is ignored.
        BigDecimal recomputedAmount = BigDecimal.ZERO;
        String currency = null;
        for (CreatePaymentRequest.OrderReference orderRef : request.getOrders()) {
            OrderViewDto order = fetchOrder(orderRef.getOrderId(), customerId);
            if (!request.getStoreId().equals(order.getStoreId())) {
                throw new BusinessRuleViolationException(
                        "Order " + orderRef.getOrderId() + " does not belong to store " + request.getStoreId());
            }
            if (!isPayableStatus(order.getStatus())) {
                throw new BusinessRuleViolationException(
                        "Order " + orderRef.getOrderId() + " is not payable (status: " + order.getStatus() + ")");
            }
            currency = order.getCurrency() != null ? order.getCurrency() : currency;
            recomputedAmount = recomputedAmount.add(order.getTotalAmount() != null ? order.getTotalAmount() : BigDecimal.ZERO);
        }
        if (recomputedAmount.signum() <= 0) {
            throw new BusinessRuleViolationException("Computed payment amount must be greater than zero");
        }

        String merchantRef = "PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Payment payment = Payment.builder()
                .customerId(customerId)
                .storeId(request.getStoreId())
                .merchantRef(merchantRef)
                .amount(recomputedAmount)
                .currency(currency != null ? currency : "USD")
                .status(Payment.PaymentStatus.INITIATED)
                .build();
        Payment savedPayment = paymentRepository.save(payment);
        final Long paymentId = savedPayment.getId();
        final String storedCurrency = savedPayment.getCurrency();

        List<OrderPayment> orderPayments = request.getOrders().stream()
                .map(o -> OrderPayment.builder()
                        .paymentId(paymentId)
                        .orderId(o.getOrderId())
                        .amount(orderPaymentAmount(o, savedPayment))
                        .currency(storedCurrency)
                        .build())
                .collect(Collectors.toList());
        orderPayments = orderPaymentRepository.saveAll(orderPayments);

        log.info("Created payment {} for customer {} covering {} order(s), amount {} (client-supplied amount ignored)",
                savedPayment.getId(), customerId, request.getOrders().size(), recomputedAmount);
        return toDto(savedPayment, orderPayments);
    }

    @Transactional(readOnly = true)
    public PaymentDto getPayment(JwtUserDetails caller, Long id) {
        Payment payment = fetchAndAssertAccess(caller, id);
        List<OrderPayment> orders = orderPaymentRepository.findByPaymentId(payment.getId());
        return toDto(payment, orders);
    }

    @Transactional(readOnly = true)
    public List<PaymentDto> getPaymentsByCustomer(JwtUserDetails caller) {
        if (caller.getUserId() == null) {
            throw new ForbiddenException("Authenticated user has no customer identity");
        }
        return paymentRepository.findByCustomerId(caller.getUserId()).stream()
                .map(p -> toDto(p, orderPaymentRepository.findByPaymentId(p.getId())))
                .collect(Collectors.toList());
    }

    /**
     * Demonstration-only completion path. It exists so the end-to-end journey
     * (order → payment → fulfilment → review) is functional without a real
     * payment provider. It is explicitly labelled as a simulation: the
     * provider transaction id is prefixed {@code SIMULATED-} and the emitted
     * event carries {@code simulated=true}.
     */
    @Transactional
    public PaymentDto simulatePaymentCompletion(JwtUserDetails caller, Long id, String method) {
        Payment payment = fetchAndAssertAccess(caller, id);
        if (payment.getStatus() != Payment.PaymentStatus.INITIATED
                && payment.getStatus() != Payment.PaymentStatus.PENDING) {
            throw new BusinessRuleViolationException(
                    "Only pending or initiated payments can be completed (current: " + payment.getStatus() + ")");
        }
        payment.setStatus(Payment.PaymentStatus.COMPLETED);
        payment.setProviderTransactionId("SIMULATED-" + UUID.randomUUID());
        payment.setGatewayMethod(method != null && !method.isBlank() ? method : "DEMO");
        paymentRepository.save(payment);

        List<OrderPayment> links = orderPaymentRepository.findByPaymentId(payment.getId());
        UUID orderId = links.isEmpty() ? null : links.get(0).getOrderId();
        eventPublisher.publishPaymentCompleted(PaymentCompletedEvent.builder()
                .paymentId(eventPaymentId(payment.getId()))
                .orderId(orderId)
                .customerId(payment.getCustomerId())
                .storeId(payment.getStoreId())
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .method(payment.getGatewayMethod())
                .simulated(true)
                .providerRef(payment.getProviderTransactionId())
                .occurredAt(Instant.now())
                .build());

        log.info("Payment {} marked COMPLETED via the simulated demo path", payment.getId());
        return toDto(payment, links);
    }

    /** Demonstration-only failure path (e.g. card declined in the demo). */
    @Transactional
    public PaymentDto simulatePaymentFailure(JwtUserDetails caller, Long id, String reason) {
        Payment payment = fetchAndAssertAccess(caller, id);
        if (payment.getStatus() != Payment.PaymentStatus.INITIATED
                && payment.getStatus() != Payment.PaymentStatus.PENDING) {
            throw new BusinessRuleViolationException(
                    "Only pending or initiated payments can be failed (current: " + payment.getStatus() + ")");
        }
        payment.setStatus(Payment.PaymentStatus.FAILED);
        paymentRepository.save(payment);

        List<OrderPayment> links = orderPaymentRepository.findByPaymentId(payment.getId());
        eventPublisher.publishPaymentFailed(PaymentFailedEvent.builder()
                .paymentId(eventPaymentId(payment.getId()))
                .orderId(links.isEmpty() ? null : links.get(0).getOrderId())
                .customerId(payment.getCustomerId())
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .method(payment.getGatewayMethod())
                .failureReason(reason != null ? reason : "simulated demo failure")
                .occurredAt(Instant.now())
                .build());

        log.info("Payment {} marked FAILED via the simulated demo path ({})", payment.getId(), reason);
        return toDto(payment, links);
    }

    /**
     * Payment ids are Long while the shared event payloads carry UUIDs; a
     * deterministic UUID derived from the payment id lets consumers correlate
     * the event with the payment without a lookup.
     */
    private static UUID eventPaymentId(Long paymentId) {
        return UUID.nameUUIDFromBytes(
                ("payment:" + paymentId).getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    private Payment fetchAndAssertAccess(JwtUserDetails caller, Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found: " + id));
        boolean isAdmin = caller.getRoles() != null && caller.getRoles().contains("ADMIN");
        if (!isAdmin && (caller.getUserId() == null || !payment.getCustomerId().equals(caller.getUserId()))) {
            throw new ForbiddenException("Payment does not belong to the authenticated customer");
        }
        return payment;
    }

    private OrderViewDto fetchOrder(UUID orderId, UUID customerId) {
        ApiResponseWrapper<OrderViewDto> response;
        try {
            response = orderClient.getOrder(orderId);
        } catch (RuntimeException e) {
            log.warn("Order service unavailable while creating payment for order {}", orderId, e);
            throw new BusinessRuleViolationException("Cannot verify order " + orderId + " right now, please retry");
        }
        if (response == null || !response.isSuccess() || response.getData() == null) {
            throw new ResourceNotFoundException("Order not found: " + orderId);
        }
        OrderViewDto order = response.getData();
        if (!customerId.equals(order.getCustomerId())) {
            throw new ForbiddenException("Order " + orderId + " does not belong to the authenticated customer");
        }
        return order;
    }

    private BigDecimal orderPaymentAmount(CreatePaymentRequest.OrderReference o, Payment payment) {
        // Each linked order's share is its own authoritative total from the
        // order service; fall back to the payment total only if unknown.
        try {
            ApiResponseWrapper<OrderViewDto> response = orderClient.getOrder(o.getOrderId());
            if (response != null && response.isSuccess() && response.getData() != null
                    && response.getData().getTotalAmount() != null) {
                return response.getData().getTotalAmount();
            }
        } catch (RuntimeException e) {
            log.warn("Could not recompute order share for {} during payment link creation", o.getOrderId());
        }
        return payment.getAmount();
    }

    private boolean isPayableStatus(String status) {
        return "PENDING".equals(status) || "PAID".equals(status);
    }

    private PaymentDto toDto(Payment payment, List<OrderPayment> orderPayments) {
        List<OrderPaymentDto> orders = orderPayments.stream()
                .map(op -> OrderPaymentDto.builder()
                        .id(op.getId())
                        .orderId(op.getOrderId())
                        .amount(op.getAmount())
                        .currency(op.getCurrency())
                        .createdAt(op.getCreatedAt())
                        .build())
                .collect(Collectors.toList());

        return PaymentDto.builder()
                .id(payment.getId())
                .merchantRef(payment.getMerchantRef())
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .status(payment.getStatus())
                .providerTransactionId(payment.getProviderTransactionId())
                .gatewayUrl(payment.getGatewayUrl())
                .gatewayMethod(payment.getGatewayMethod())
                .gatewayDomain(payment.getGatewayDomain())
                .orders(orders)
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .build();
    }
}
