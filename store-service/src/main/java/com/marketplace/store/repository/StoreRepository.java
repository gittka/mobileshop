package com.marketplace.store.repository;

import com.marketplace.store.entity.Store;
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
public interface StoreRepository extends JpaRepository<Store, UUID> {

    Optional<Store> findBySlug(String slug);

    List<Store> findByOwnerIdOrderByCreatedAtDesc(UUID ownerId);

    Page<Store> findByOwnerId(UUID ownerId, Pageable pageable);

    List<Store> findByStatusOrderByCreatedAtDesc(Store.StoreStatus status);

    Page<Store> findByStatus(Store.StoreStatus status, Pageable pageable);

    Page<Store> findByIsActiveTrueOrderByRatingAverageDescTotalSalesDesc(Pageable pageable);

    @Query("SELECT s FROM Store s WHERE s.isActive = true AND (s.name ILIKE %:query% OR s.description ILIKE %:query%)")
    Page<Store> searchActiveStores(@Param("query") String query, Pageable pageable);

    @Query("SELECT s FROM Store s WHERE s.isActive = true ORDER BY s.ratingAverage DESC, s.totalSales DESC")
    Page<Store> findTopRatedStores(Pageable pageable);

    @Query("SELECT s FROM Store s WHERE s.isActive = true ORDER BY s.totalSales DESC")
    Page<Store> findTopSellingStores(Pageable pageable);

    @Query("SELECT s FROM Store s WHERE s.isActive = true ORDER BY s.createdAt DESC")
    Page<Store> findNewestStores(Pageable pageable);

    boolean existsBySlug(String slug);

    boolean existsByOwnerIdAndId(UUID ownerId, UUID storeId);

    long countByOwnerId(UUID ownerId);

    long countByStatus(Store.StoreStatus status);
}