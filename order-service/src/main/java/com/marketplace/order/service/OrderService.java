package com.marketplace.order.service;

import com.marketplace.common.security.JwtUserDetails;
import com.marketplace.common.exception.ResourceNotFoundException;
import com.marketplace.common.exception.ForbiddenException;
import com.marketplace.order.client.CatalogClient;
import com.marketplace.order.client.dto.CatalogProductViewDto;
import com.marketplace.order.client.dto.CatalogVariantViewDto;
import com.marketplace.order.dto.CreateOrderRequest;
import com.marketplace.order.dto.OrderDto;
import com.marketplace.order.dto.OrderItemDto;
import com.marketplace.order.entity.Order;
import com.marketplace.order.entity.OrderItem;
import com.marketplace.order.mapper.OrderMapper;
import com.marketplace.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Order service.
 *
 * <p>Security rule honored here: order amounts are NEVER trusted from the
 * client. Every item price is re-fetched from the catalog reference data
 * (variant price, falling back to the product base price) and the order totals
 * are recomputed server-side before persistence.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CatalogClient catalogClient;
    private final OrderMapper orderMapper;
    private final OrderEventPublisher eventPublisher;

    @Transactional
    public OrderDto createOrder(JwtUserDetails user, CreateOrderRequest request) {
        UUID storeId = request.getStoreId();

        Map<UUID, List<CreateOrderRequest.OrderItemRequest>> byProduct = request.getItems().stream()
                .collect(Collectors.groupingBy(CreateOrderRequest.OrderItemRequest::getProductId));

        Map<UUID, CatalogProductViewDto> products = new HashMap<>();
        for (UUID productId : byProduct.keySet()) {
            products.put(productId, catalogClient.getProductById(productId));
        }

        List<OrderItem> items = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        String currency = "USD";

        for (CreateOrderRequest.OrderItemRequest itemReq : request.getItems()) {
            CatalogProductViewDto product = products.get(itemReq.getProductId());
            if (product == null) {
                throw new ResourceNotFoundException("Product not found: " + itemReq.getProductId());
            }
            if (!storeId.equals(product.getStoreId())) {
                throw new ResourceNotFoundException(
                        "Product " + itemReq.getProductId() + " does not belong to store " + storeId);
            }
            if (!"ACTIVE".equals(product.getStatus())) {
                throw new ForbiddenException("Product is not available for purchase: " + itemReq.getProductId());
            }

            BigDecimal unitPrice;
            String sku;
            if (itemReq.getVariantId() != null) {
                CatalogVariantViewDto variant = product.getVariants() == null ? null
                        : product.getVariants().stream()
                                .filter(v -> itemReq.getVariantId().equals(v.getId()))
                                .findFirst()
                                .orElseThrow(() -> new ResourceNotFoundException(
                                        "Variant not found: " + itemReq.getVariantId()));
                unitPrice = variant.getPrice();
                sku = variant.getSku();
            } else {
                unitPrice = product.getBasePrice();
                sku = product.getSku();
            }

            int quantity = Math.max(1, itemReq.getQuantity());
            totalAmount = totalAmount.add(unitPrice.multiply(BigDecimal.valueOf(quantity)));

            items.add(OrderItem.builder()
                    .id(UUID.randomUUID())
                    .productId(itemReq.getProductId())
                    .variantId(itemReq.getVariantId())
                    .quantity(quantity)
                    .priceAtPurchase(unitPrice)
                    .productName(product.getName())
                    .sku(sku)
                    .build());

            currency = product.getCurrency();
        }

        Order order = Order.builder()
                .id(UUID.randomUUID())
                .customerId(user.getUserId())
                .storeId(storeId)
                .status(Order.OrderStatus.PENDING)
                .totalAmount(totalAmount)
                .currency(currency)
                .shippingAddressId(request.getShippingAddressId())
                .billingAddressId(request.getBillingAddressId())
                .items(items)
                .build();

        orderRepository.save(order);
        log.info("Created order {} for customer {} ({} items), total {} {}",
                order.getId(), user.getUserId(), items.size(), totalAmount, currency);

        OrderDto dto = toDto(order);
        eventPublisher.publishOrderCreated(order, dto.getItems());
        return dto;
    }

    @Transactional(readOnly = true)
    public OrderDto getOrderById(JwtUserDetails user, UUID orderId) {
        Order order = orderRepository.findByIdAndCustomerId(orderId, user.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
        return toDto(order);
    }

    /**
     * Internal cross-service check: has this customer a DELIVERED order with
     * this store that contains the given product? Used by the review service
     * to enforce proof-of-purchase. The caller's identity is verified by the
     * gateway; the method never trusts request-side amounts.
     */
    @Transactional(readOnly = true)
    public boolean isReviewEligible(JwtUserDetails caller, UUID customerId, UUID productId, UUID orderId) {
        List<Order> candidates;
        if (orderId != null) {
            Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
            if (!order.getCustomerId().equals(customerId)) {
                throw new ForbiddenException("Order does not belong to the requested customer");
            }
            if (caller.getUserId() != null && !caller.getUserId().equals(customerId)) {
                // The calling service account must be the customer itself unless
                // it is the same principal; a different user may not probe it.
                throw new ForbiddenException("Cannot query another customer's review eligibility");
            }
            candidates = List.of(order);
        } else {
            candidates = orderRepository.findByCustomerId(customerId);
        }
        for (Order order : candidates) {
            if (!Order.OrderStatus.DELIVERED.name().equals(order.getStatus().name())) {
                continue;
            }
            boolean contains = order.getItems().stream()
                    .anyMatch(item -> item.getProductId().equals(productId));
            if (contains) {
                return true;
            }
        }
        return false;
    }

    @Transactional(readOnly = true)
    public List<OrderDto> getOrdersByCustomer(JwtUserDetails user) {
        return orderRepository.findByCustomerId(user.getUserId()).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<OrderDto> getOrdersByStore(UUID storeId) {
        return orderRepository.findByStoreId(storeId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public OrderDto updateStatus(UUID orderId, Order.OrderStatus newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
        String fromStatus = order.getStatus() != null ? order.getStatus().name() : null;
        order.setStatus(newStatus);
        orderRepository.save(order);
        eventPublisher.publishStatusChanged(order, fromStatus, newStatus.name());
        return toDto(order);
    }

    /**
     * Idempotently mark an order as paid, advancing it from {@code PENDING} to
     * {@code PAID}. Invoked by the {@code payment.completed} Kafka consumer.
     *
     * <p>Only a PENDING order is advanced; any other state is left untouched so
     * a redelivered event — or an event that arrives after the order was already
     * moved (e.g. by the seller) — cannot regress or duplicate the transition.
     * When a transition occurs the {@code order.status.changed} event is
     * re-published so downstream notification fan-out sees the new state.
     *
     * @return true if the order was advanced, false if it was already paid/closed.
     */
    @Transactional
    public boolean markAsPaid(UUID orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
        if (order.getStatus() != Order.OrderStatus.PENDING) {
            log.info("Order {} already in {} — skipping paid transition", orderId, order.getStatus());
            return false;
        }
        order.setStatus(Order.OrderStatus.PAID);
        orderRepository.save(order);
        eventPublisher.publishStatusChanged(order, "PENDING", "PAID");
        log.info("Order {} advanced PENDING -> PAID", orderId);
        return true;
    }

    /**
     * Seller-side status update with ownership check: a seller may only update
     * orders that belong to their own store.
     */
    @Transactional
    public OrderDto updateStatusForStore(UUID orderId, Order.OrderStatus newStatus, JwtUserDetails seller) {
        if (seller.getStoreId() == null) {
            throw new ForbiddenException("Authenticated user has no associated store");
        }
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
        if (!order.getStoreId().equals(seller.getStoreId())) {
            throw new ForbiddenException("Order does not belong to the authenticated user's store");
        }
        String fromStatus = order.getStatus() != null ? order.getStatus().name() : null;
        order.setStatus(newStatus);
        orderRepository.save(order);
        eventPublisher.publishStatusChanged(order, fromStatus, newStatus.name());
        return toDto(order);
    }

    private OrderDto toDto(Order order) {
        List<OrderItemDto> itemDtos = orderMapper.toItemDtos(order.getItems());
        return OrderDto.builder()
                .id(order.getId())
                .customerId(order.getCustomerId())
                .storeId(order.getStoreId())
                .status(order.getStatus().name())
                .totalAmount(order.getTotalAmount())
                .currency(order.getCurrency())
                .shippingAddressId(order.getShippingAddressId())
                .billingAddressId(order.getBillingAddressId())
                .items(itemDtos)
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }
}
