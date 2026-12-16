package com.marketplace.messaging.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConversationDto {
    private UUID id;
    private UUID customerId;
    private UUID storeId;
    private UUID orderId;
    private String subject;
    private Integer unreadCount;
    private Instant createdAt;
    private Instant updatedAt;
}
