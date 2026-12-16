package com.marketplace.notification.repository;

import com.marketplace.notification.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.UUID;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    Page<Notification> findByRecipientIdOrderByCreatedAtDesc(UUID recipientId, Pageable pageable);

    Page<Notification> findByRecipientIdAndIsReadFalseOrderByCreatedAtDesc(UUID recipientId, Pageable pageable);

    long countByRecipientIdAndIsReadFalse(UUID recipientId);

    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true, n.readAt = :readAt " +
            "WHERE n.recipientId = :recipientId AND n.isRead = false")
    int markAllRead(@Param("recipientId") UUID recipientId, @Param("readAt") Instant readAt);

    /** Dedup guard: a redelivered Kafka event must not create a second row. */
    boolean existsByEventIdAndRecipientIdAndType(String eventId, UUID recipientId, String type);

    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true, n.readAt = :readAt " +
            "WHERE n.id = :id AND n.recipientId = :recipientId AND n.isRead = false")
    int markRead(@Param("id") Long id, @Param("recipientId") UUID recipientId, @Param("readAt") Instant readAt);

    @Modifying
    @Query("UPDATE Notification n SET n.emailSent = true WHERE n.id = :id")
    int markEmailSent(@Param("id") Long id);
}
