package com.marketplace.admin.repository;

import com.marketplace.admin.entity.AuditEntityType;
import com.marketplace.admin.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Append-only access to the moderation audit trail. There is no delete or
 * update mapper: once an action is recorded it is permanent, which is what
 * makes the trail trustworthy.
 */
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    Page<AuditLog> findByEntityTypeAndEntityId(AuditEntityType entityType, UUID entityId, Pageable pageable);

    Page<AuditLog> findByActorId(UUID actorId, Pageable pageable);

    Page<AuditLog> findByEntityType(AuditEntityType entityType, Pageable pageable);
}
