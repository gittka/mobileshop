package com.marketplace.store.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.marketplace.store.entity.StoreStaff;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class StoreStaffDto {

    private UUID id;
    private UUID storeId;
    private UUID userId;

    @NotNull
    private StoreStaff.StaffRole role = StoreStaff.StaffRole.STAFF;

    private String permissions;
    private Boolean isActive = true;

    private UUID invitedBy;
    private LocalDateTime invitedAt;
    private LocalDateTime acceptedAt;
    private LocalDateTime createdAt;

    public static StoreStaffDto fromEntity(StoreStaff staff) {
        if (staff == null) return null;
        return StoreStaffDto.builder()
                .id(staff.getId())
                .storeId(staff.getStoreId())
                .userId(staff.getUserId())
                .role(staff.getRole())
                .permissions(staff.getPermissions())
                .isActive(staff.getIsActive())
                .invitedBy(staff.getInvitedBy())
                .invitedAt(staff.getInvitedAt())
                .acceptedAt(staff.getAcceptedAt())
                .createdAt(staff.getCreatedAt())
                .build();
    }
}