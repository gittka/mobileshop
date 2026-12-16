package com.marketplace.order.repository;

import com.marketplace.order.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> {
    List<Order> findByCustomerId(UUID customerId);
    List<Order> findByStoreId(UUID storeId);
    Optional<Order> findByIdAndCustomerId(UUID id, UUID customerId);
    Optional<Order> findByIdAndStoreId(UUID id, UUID storeId);
}
