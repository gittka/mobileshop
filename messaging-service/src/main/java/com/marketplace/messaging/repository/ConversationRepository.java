package com.marketplace.messaging.repository;

import com.marketplace.messaging.entity.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConversationRepository extends JpaRepository<Conversation, UUID> {

    List<Conversation> findByCustomerId(UUID customerId);
    List<Conversation> findByStoreId(UUID storeId);
    Optional<Conversation> findByCustomerIdAndStoreIdAndOrderId(UUID customerId, UUID storeId, UUID orderId);
}
