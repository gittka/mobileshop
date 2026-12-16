package com.marketplace.catalog.repository;

import com.marketplace.catalog.entity.Collection;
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
public interface CollectionRepository extends JpaRepository<Collection, UUID> {

    Optional<Collection> findByStoreIdAndSlug(UUID storeId, String slug);

    List<Collection> findByStoreId(UUID storeId);

    Page<Collection> findByStoreId(UUID storeId, Pageable pageable);

    List<Collection> findByStoreIdAndIsActiveTrue(UUID storeId);

    Page<Collection> findByStoreIdAndIsActiveTrue(UUID storeId, Pageable pageable);

    boolean existsByStoreIdAndSlug(UUID storeId, String slug);

    boolean existsByStoreIdAndSlugAndIdNot(UUID storeId, String slug, UUID id);

    @Query("SELECT c FROM Collection c WHERE c.storeId = :storeId AND c.isActive = true ORDER BY c.sortOrder ASC, c.name ASC")
    List<Collection> findActiveByStoreIdOrdered(@Param("storeId") UUID storeId);
}