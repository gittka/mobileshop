package com.marketplace.notification.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Minimal user view as returned by the identity service's internal
 * lookup endpoint ({@code /internal/users/{id}}). The e-mail address is
 * null for unknown or deactivated users — callers must treat that as
 * "no valid contact address".
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class InternalUserViewDto {
    private UUID id;
    private String email;
    private String firstName;
    private String lastName;
    private boolean active;
    private boolean emailVerified;
}
