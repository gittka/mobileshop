package com.marketplace.messaging.repository;

import com.marketplace.messaging.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface MessageRepository extends JpaRepository<Message, UUID> {

    List<Message> findByConversationIdOrderByCreatedAtAsc(UUID conversationId);

    List<Message> findByConversationIdAndSenderIdNot(UUID conversationId, UUID senderId);

    List<Message> findByConversationIdAndSenderIdNotAndIsReadFalse(UUID conversationId, UUID senderId);

    int countByConversationIdAndSenderIdNotAndIsReadFalse(UUID conversationId, UUID senderId);

    List<Message> findByConversationIdAndCreatedAtAfter(UUID conversationId, Instant since);
}
