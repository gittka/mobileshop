package com.marketplace.catalog.repository;

import com.marketplace.catalog.entity.Brand;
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
public interface BrandRepository extends JpaRepository<Brand, UUID> {

    Optional<Brand> findBySlug(String slug);

    Page<Brand> findByIsActiveTrue(Pageable pageable);

    List<Brand> findByIsActiveTrueOrderBySortOrderAscNameAsc();

    boolean existsBySlug(String slug);

    boolean existsBySlugAndIdNot(String slug, UUID id);

    @Query("SELECT b FROM Brand b WHERE b.isActive = true AND (b.name ILIKE %:search% OR b.description ILIKE %:search%) ORDER BY b.sortOrder ASC, b.name ASC")
    List<Brand> searchActiveBrands(@Param("search") String search);
}