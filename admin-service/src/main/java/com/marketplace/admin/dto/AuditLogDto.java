package com.marketplace.admin.dto;

import com.marketplace.admin.entity.AuditLog;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

/**
 * Read view of an audit row returned to the admin console.
 */
@Data
@Builder
public class AuditLogDto {
    private Long id;
    private String entityType;
    private UUID entityId;
    private String action;
    private UUID actorId;
    private String detail;
    private Instant createdAt;

    public static AuditLogDto from(AuditLog entity) {
        if (entity == null) {
            return null;
        }
        return AuditLogDto.builder()
                .id(entity.getId())
                .entityType(entity.getEntityType() == null ? null : entity.getEntityType().name())
                .entityId(entity.getEntityId())
                .action(entity.getAction())
                .actorId(entity.getActorId())
                .detail(entity.getDetail())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
