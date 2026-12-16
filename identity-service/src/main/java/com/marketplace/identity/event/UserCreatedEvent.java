package com.marketplace.identity.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Payload carried inside {@code BaseEvent.data} on the {@code user.created} topic.
 * Consumed by the user, store and notification services so that a freshly
 * registered account can fan out into the rest of the platform.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserCreatedEvent {
    private UUID userId;
    private String email;
    private String firstName;
    private String lastName;
    private String phone;
    private List<String> roles;
    private Instant occurredAt;
}
