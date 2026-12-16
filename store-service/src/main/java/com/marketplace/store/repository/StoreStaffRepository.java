package com.marketplace.store.repository;

import com.marketplace.store.entity.StoreStaff;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StoreStaffRepository extends JpaRepository<StoreStaff, UUID> {

    Optional<StoreStaff> findByStoreIdAndUserId(UUID storeId, UUID userId);

    List<StoreStaff> findByStoreIdAndIsActiveTrue(UUID storeId);

    List<StoreStaff> findByUserIdAndIsActiveTrue(UUID userId);

    Page<StoreStaff> findByStoreId(UUID storeId, Pageable pageable);

    Page<StoreStaff> findByUserId(UUID userId, Pageable pageable);

    boolean existsByStoreIdAndUserId(UUID storeId, UUID userId);

    boolean existsByStoreIdAndRole(UUID storeId, StoreStaff.StaffRole role);

    long countByStoreIdAndIsActiveTrue(UUID storeId);

    @Query("SELECT s FROM StoreStaff s WHERE s.storeId = :storeId AND s.isActive = true AND s.role = :role")
    List<StoreStaff> findByStoreIdAndRole(@Param("storeId") UUID storeId, @Param("role") StoreStaff.StaffRole role);
}