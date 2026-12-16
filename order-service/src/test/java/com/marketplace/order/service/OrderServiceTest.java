package com.marketplace.order.service;

import com.marketplace.common.exception.ForbiddenException;
import com.marketplace.common.exception.ResourceNotFoundException;
import com.marketplace.common.security.JwtUserDetails;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link OrderService}. All collaborators are mocked — no
 * Spring context, no database, no Kafka.
 */
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    private static final UUID SELLER1 = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID CUSTOMER1 = UUID.fromString("33333333-3333-3333-3333-333333333333");
    private static final UUID STORE1 = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
    private static final UUID P1 = UUID.fromString("b0000000-0000-0000-0000-000000000001");
    private static final UUID D1 = UUID.fromString("d0000000-0000-0000-0000-000000000001");
    private static final UUID ORDER1 = UUID.fromString("f0000000-0000-0000-0000-000000000001");

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private CatalogClient catalogClient;
    @Mock
    private OrderMapper orderMapper;
    @Mock
    private OrderEventPublisher eventPublisher;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(orderRepository, catalogClient, orderMapper, eventPublisher);
    }

    private static JwtUserDetails customer(UUID id) {
        return JwtUserDetails.builder().userId(id).build();
    }

    private static CatalogProductViewDto activeProduct(UUID product, UUID store, String name,
                                                       String sku, BigDecimal base, CatalogVariantViewDto... variants) {
        return CatalogProductViewDto.builder()
                .id(product)
                .storeId(store)
                .name(name)
                .sku(sku)
                .status("ACTIVE")
                .basePrice(base)
                .currency("EUR")
                .variants(List.of(variants))
                .build();
    }

    private static CatalogVariantViewDto variant(UUID id, String sku, String price) {
        return CatalogVariantViewDto.builder()
                .id(id)
                .sku(sku)
                .price(new BigDecimal(price))
                .build();
    }

    @Test
    void createOrder_recomputesPriceServerSideAndPublishes() {
        CreateOrderRequest req = new CreateOrderRequest();
        req.setStoreId(STORE1);
        CreateOrderRequest.OrderItemRequest item = new CreateOrderRequest.OrderItemRequest();
        item.setProductId(P1);
        item.setVariantId(D1);
        item.setQuantity(2);
        req.setItems(List.of(item));

        when(catalogClient.getProductById(P1)).thenReturn(
                activeProduct(P1, STORE1, "Fromage de chèvre affiné", "EPIC-CHEVRE-001",
                        new BigDecimal("14.90"), variant(D1, "EPIC-CHEVRE-001", "14.90")));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));
        when(orderMapper.toItemDtos(any())).thenAnswer(inv -> List.of(new OrderItemDto()));

        OrderDto dto = orderService.createOrder(customer(CUSTOMER1), req);

        assertThat(dto.getCustomerId()).isEqualTo(CUSTOMER1);
        assertThat(dto.getStoreId()).isEqualTo(STORE1);
        assertThat(dto.getStatus()).isEqualTo("PENDING");
        // 14.90 * 2 = 29.80, recomputed from the catalog, not from the client.
        assertThat(dto.getTotalAmount()).isEqualByComparingTo(new BigDecimal("29.80"));
        assertThat(dto.getCurrency()).isEqualTo("EUR");
        assertThat(dto.getItems()).hasSize(1);
        verify(orderRepository).save(any(Order.class));
        verify(eventPublisher).publishOrderCreated(any(Order.class), any());
    }

    @Test
    void createOrder_rejectsProductOfAnotherStore() {
        CreateOrderRequest req = new CreateOrderRequest();
        req.setStoreId(STORE1);
        CreateOrderRequest.OrderItemRequest item = new CreateOrderRequest.OrderItemRequest();
        item.setProductId(P1);
        item.setVariantId(D1);
        item.setQuantity(1);
        req.setItems(List.of(item));

        // Product belongs to STORE2, but the request claims STORE1.
        when(catalogClient.getProductById(P1)).thenReturn(
                activeProduct(P1, UUID.randomUUID(), "Other", "SKU", BigDecimal.TEN,
                        variant(D1, "SKU", "10.00")));

        assertThatThrownBy(() -> orderService.createOrder(customer(CUSTOMER1), req))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("does not belong to store");
    }

    @Test
    void createOrder_rejectsInactiveProduct() {
        CreateOrderRequest req = new CreateOrderRequest();
        req.setStoreId(STORE1);
        CreateOrderRequest.OrderItemRequest item = new CreateOrderRequest.OrderItemRequest();
        item.setProductId(P1);
        item.setVariantId(D1);
        item.setQuantity(1);
        req.setItems(List.of(item));

        CatalogProductViewDto product = activeProduct(P1, STORE1, "X", "SKU", BigDecimal.TEN,
                variant(D1, "SKU", "10.00"));
        product.setStatus("ARCHIVED");
        when(catalogClient.getProductById(P1)).thenReturn(product);

        assertThatThrownBy(() -> orderService.createOrder(customer(CUSTOMER1), req))
                .isInstanceOf(ForbiddenException.class)
                .hasMessageContaining("not available");
    }

    @Test
    void getOrderById_unknownOrderThrows() {
        when(orderRepository.findByIdAndCustomerId(ORDER1, CUSTOMER1)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> orderService.getOrderById(customer(CUSTOMER1), ORDER1))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getOrderById_returnsDtoWhenOrderBelongsToCustomer() {
        Order order = Order.builder()
                .id(ORDER1)
                .customerId(CUSTOMER1)
                .storeId(STORE1)
                .status(Order.OrderStatus.DELIVERED)
                .totalAmount(new BigDecimal("61.80"))
                .currency("EUR")
                .items(List.of(OrderItem.builder().productId(P1).build()))
                .build();
        when(orderRepository.findByIdAndCustomerId(ORDER1, CUSTOMER1)).thenReturn(Optional.of(order));
        when(orderMapper.toItemDtos(any())).thenReturn(List.of(new OrderItemDto()));

        OrderDto dto = orderService.getOrderById(customer(CUSTOMER1), ORDER1);
        assertThat(dto.getId()).isEqualTo(ORDER1);
        assertThat(dto.getStatus()).isEqualTo("DELIVERED");
    }

    @Test
    void isReviewEligible_trueForDeliveredOrderContainingProduct() {
        Order order = Order.builder()
                .id(ORDER1)
                .customerId(CUSTOMER1)
                .storeId(STORE1)
                .status(Order.OrderStatus.DELIVERED)
                .items(List.of(OrderItem.builder().productId(P1).build()))
                .build();
        when(orderRepository.findById(ORDER1)).thenReturn(Optional.of(order));

        assertThat(orderService.isReviewEligible(customer(CUSTOMER1), CUSTOMER1, P1, ORDER1)).isTrue();
    }

    @Test
    void isReviewEligible_falseWhenOrderNotDelivered() {
        Order order = Order.builder()
                .id(ORDER1)
                .customerId(CUSTOMER1)
                .storeId(STORE1)
                .status(Order.OrderStatus.PENDING)
                .items(List.of(OrderItem.builder().productId(P1).build()))
                .build();
        when(orderRepository.findById(ORDER1)).thenReturn(Optional.of(order));

        assertThat(orderService.isReviewEligible(customer(CUSTOMER1), CUSTOMER1, P1, ORDER1)).isFalse();
    }

    @Test
    void isReviewEligible_falseWhenProductNotInOrder() {
        Order order = Order.builder()
                .id(ORDER1)
                .customerId(CUSTOMER1)
                .storeId(STORE1)
                .status(Order.OrderStatus.DELIVERED)
                .items(List.of(OrderItem.builder().productId(UUID.randomUUID()).build()))
                .build();
        when(orderRepository.findById(ORDER1)).thenReturn(Optional.of(order));

        assertThat(orderService.isReviewEligible(customer(CUSTOMER1), CUSTOMER1, P1, ORDER1)).isFalse();
    }

    @Test
    void isReviewEligible_blocksProbingAnotherCustomer() {
        Order order = Order.builder()
                .id(ORDER1)
                .customerId(CUSTOMER1)
                .storeId(STORE1)
                .status(Order.OrderStatus.DELIVERED)
                .items(List.of(OrderItem.builder().productId(P1).build()))
                .build();
        when(orderRepository.findById(ORDER1)).thenReturn(Optional.of(order));
        // A different authenticated principal probing CUSTOMER1's order.
        UUID otherCustomer = UUID.randomUUID();

        assertThatThrownBy(() -> orderService.isReviewEligible(customer(otherCustomer), CUSTOMER1, P1, ORDER1))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void markAsPaid_advancesPendingOrderAndPublishes() {
        Order order = Order.builder()
                .id(ORDER1)
                .customerId(CUSTOMER1)
                .storeId(STORE1)
                .status(Order.OrderStatus.PENDING)
                .build();
        when(orderRepository.findById(ORDER1)).thenReturn(Optional.of(order));

        assertThat(orderService.markAsPaid(ORDER1)).isTrue();
        assertThat(order.getStatus()).isEqualTo(Order.OrderStatus.PAID);
        verify(orderRepository).save(order);
        verify(eventPublisher).publishStatusChanged(eq(order), eq("PENDING"), eq("PAID"));
    }

    @Test
    void markAsPaid_idempotentWhenAlreadyPaid() {
        Order order = Order.builder()
                .id(ORDER1)
                .customerId(CUSTOMER1)
                .storeId(STORE1)
                .status(Order.OrderStatus.PAID)
                .build();
        when(orderRepository.findById(ORDER1)).thenReturn(Optional.of(order));

        assertThat(orderService.markAsPaid(ORDER1)).isFalse();
        assertThat(order.getStatus()).isEqualTo(Order.OrderStatus.PAID);
        verify(eventPublisher, never()).publishStatusChanged(any(), any(), any());
    }

    @Test
    void updateStatusForStore_blocksSellerWithoutStore() {
        JwtUserDetails seller = JwtUserDetails.builder().userId(SELLER1).build();
        assertThatThrownBy(() ->
                orderService.updateStatusForStore(ORDER1, Order.OrderStatus.SHIPPED, seller))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void updateStatusForStore_blocksForeignStore() {
        JwtUserDetails foreignSeller = JwtUserDetails.builder().userId(SELLER1).storeId(UUID.randomUUID()).build();
        Order order = Order.builder()
                .id(ORDER1)
                .storeId(STORE1)
                .status(Order.OrderStatus.PENDING)
                .build();
        when(orderRepository.findById(ORDER1)).thenReturn(Optional.of(order));

        assertThatThrownBy(() ->
                orderService.updateStatusForStore(ORDER1, Order.OrderStatus.SHIPPED, foreignSeller))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void updateStatusForStore_allowsOwningSellerToAdvance() {
        JwtUserDetails seller = JwtUserDetails.builder().userId(SELLER1).storeId(STORE1).build();
        Order order = Order.builder()
                .id(ORDER1)
                .storeId(STORE1)
                .customerId(CUSTOMER1)
                .status(Order.OrderStatus.PENDING)
                .build();
        when(orderRepository.findById(ORDER1)).thenReturn(Optional.of(order));
        when(orderRepository.save(order)).thenReturn(order);
        when(orderMapper.toItemDtos(any())).thenReturn(List.of());

        OrderDto dto = orderService.updateStatusForStore(ORDER1, Order.OrderStatus.SHIPPED, seller);
        assertThat(dto.getStatus()).isEqualTo("SHIPPED");
        verify(eventPublisher).publishStatusChanged(eq(order), eq("PENDING"), eq("SHIPPED"));
    }
}
