package com.marketplace.store.repository;

import com.marketplace.store.entity.StoreFollower;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface StoreFollowerRepository extends JpaRepository<StoreFollower, UUID> {

    Optional<StoreFollower> findByStoreIdAndUserId(UUID storeId, UUID userId);

    boolean existsByStoreIdAndUserId(UUID storeId, UUID userId);

    long countByStoreId(UUID storeId);

    long countByUserId(UUID userId);

    void deleteByStoreIdAndUserId(UUID storeId, UUID userId);
}