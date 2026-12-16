package com.marketplace.store.service;

import com.marketplace.common.exception.ResourceNotFoundException;
import com.marketplace.common.exception.ValidationException;
import com.marketplace.store.dto.StoreStaffDto;
import com.marketplace.store.entity.StoreStaff;
import com.marketplace.store.repository.StoreRepository;
import com.marketplace.store.repository.StoreStaffRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class StoreStaffService {

    private final StoreStaffRepository staffRepository;
    private final StoreRepository storeRepository;

    public StoreStaffDto inviteStaff(UUID storeId, UUID inviterId, StoreStaffDto staffDto) {
        // Verify store exists
        storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found: " + storeId));

        // Check if user is already staff
        if (staffRepository.existsByStoreIdAndUserId(storeId, staffDto.getUserId())) {
            throw new ValidationException("User is already a staff member of this store");
        }

        // Only one owner allowed
        if (staffDto.getRole() == StoreStaff.StaffRole.OWNER) {
            boolean hasOwner = staffRepository.existsByStoreIdAndRole(storeId, StoreStaff.StaffRole.OWNER);
            if (hasOwner) {
                throw new ValidationException("Store already has an owner");
            }
        }

        StoreStaff staff = StoreStaff.builder()
                .storeId(storeId)
                .userId(staffDto.getUserId())
                .role(staffDto.getRole())
                .permissions(staffDto.getPermissions())
                .isActive(false) // Will be activated when accepted
                .invitedBy(inviterId)
                .invitedAt(LocalDateTime.now())
                .build();

        StoreStaff saved = staffRepository.save(staff);
        log.info("Staff invited to store: {} by user: {}", storeId, inviterId);
        return StoreStaffDto.fromEntity(saved);
    }

    public StoreStaffDto acceptInvitation(UUID storeId, UUID userId) {
        StoreStaff staff = staffRepository.findByStoreIdAndUserId(storeId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Invitation not found"));

        if (staff.getAcceptedAt() != null) {
            throw new ValidationException("Invitation already accepted");
        }

        staff.setIsActive(true);
        staff.setAcceptedAt(LocalDateTime.now());

        StoreStaff saved = staffRepository.save(staff);
        log.info("Staff invitation accepted: store: {}, user: {}", storeId, userId);
        return StoreStaffDto.fromEntity(saved);
    }

    public StoreStaffDto updateStaffRole(UUID storeId, UUID inviterId, UUID staffId, StoreStaffDto staffDto) {
        StoreStaff staff = staffRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found: " + staffId));

        if (!staff.getStoreId().equals(storeId)) {
            throw new ResourceNotFoundException("Staff not found for store: " + storeId);
        }

        // Cannot change owner role
        if (staff.getRole() == StoreStaff.StaffRole.OWNER) {
            throw new ValidationException("Cannot change owner role");
        }

        // Only one owner allowed
        if (staffDto.getRole() == StoreStaff.StaffRole.OWNER) {
            boolean hasOwner = staffRepository.existsByStoreIdAndRole(storeId, StoreStaff.StaffRole.OWNER);
            if (hasOwner && staff.getRole() != StoreStaff.StaffRole.OWNER) {
                throw new ValidationException("Store already has an owner");
            }
        }

        staff.setRole(staffDto.getRole());
        staff.setPermissions(staffDto.getPermissions());
        staff.setIsActive(staffDto.getIsActive());

        StoreStaff saved = staffRepository.save(staff);
        log.info("Staff role updated: {} by user: {}", staffId, inviterId);
        return StoreStaffDto.fromEntity(saved);
    }

    public void removeStaff(UUID storeId, UUID inviterId, UUID staffId) {
        StoreStaff staff = staffRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found: " + staffId));

        if (!staff.getStoreId().equals(storeId)) {
            throw new ResourceNotFoundException("Staff not found for store: " + storeId);
        }

        // Cannot remove owner
        if (staff.getRole() == StoreStaff.StaffRole.OWNER) {
            throw new ValidationException("Cannot remove store owner");
        }

        staffRepository.delete(staff);
        log.info("Staff removed from store: {} by user: {}", storeId, inviterId);
    }

    public List<StoreStaffDto> getStoreStaff(UUID storeId) {
        return staffRepository.findByStoreIdAndIsActiveTrue(storeId)
                .stream()
                .map(StoreStaffDto::fromEntity)
                .collect(Collectors.toList());
    }

    public Page<StoreStaffDto> getStoreStaffPaged(UUID storeId, Pageable pageable) {
        return staffRepository.findByStoreId(storeId, pageable).map(StoreStaffDto::fromEntity);
    }

    public List<StoreStaffDto> getUserStores(UUID userId) {
        return staffRepository.findByUserIdAndIsActiveTrue(userId)
                .stream()
                .map(StoreStaffDto::fromEntity)
                .collect(Collectors.toList());
    }

    public Page<StoreStaffDto> getUserStoresPaged(UUID userId, Pageable pageable) {
        return staffRepository.findByUserId(userId, pageable).map(StoreStaffDto::fromEntity);
    }

    public StoreStaffDto getStaff(UUID storeId, UUID staffId) {
        StoreStaff staff = staffRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found: " + staffId));

        if (!staff.getStoreId().equals(storeId)) {
            throw new ResourceNotFoundException("Staff not found for store: " + storeId);
        }

        return StoreStaffDto.fromEntity(staff);
    }

    public boolean isStaffMember(UUID storeId, UUID userId) {
        return staffRepository.findByStoreIdAndUserId(storeId, userId)
                .map(StoreStaff::getIsActive)
                .orElse(false);
    }

    public boolean isOwner(UUID storeId, UUID userId) {
        return staffRepository.findByStoreIdAndUserId(storeId, userId)
                .filter(s -> s.getRole() == StoreStaff.StaffRole.OWNER)
                .filter(StoreStaff::getIsActive)
                .isPresent();
    }

    public boolean hasPermission(UUID storeId, UUID userId, String permission) {
        return staffRepository.findByStoreIdAndUserId(storeId, userId)
                .filter(StoreStaff::getIsActive)
                .map(s -> {
                    if (s.getPermissions() != null) {
                        return s.getPermissions().contains(permission);
                    }
                    // Default permissions based on role
                    return switch (s.getRole()) {
                        case OWNER, MANAGER -> true;
                        case STAFF -> permission.equals("view_products") || permission.equals("manage_orders");
                        case VIEWER -> permission.equals("view_products") || permission.equals("view_orders");
                    };
                })
                .orElse(false);
    }
}