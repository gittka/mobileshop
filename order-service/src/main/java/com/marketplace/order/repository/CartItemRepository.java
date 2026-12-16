package com.marketplace.order.repository;

import com.marketplace.order.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CartItemRepository extends JpaRepository<CartItem, UUID> {
    List<CartItem> findByCustomerId(UUID customerId);
    Optional<CartItem> findByCustomerIdAndProductIdAndVariantId(UUID customerId, UUID productId, UUID variantId);
    Optional<CartItem> findByCustomerIdAndProductIdAndVariantIdIsNull(UUID customerId, UUID productId);
    void deleteByCustomerId(UUID customerId);
}
