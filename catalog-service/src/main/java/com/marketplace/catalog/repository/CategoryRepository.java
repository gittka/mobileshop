package com.marketplace.catalog.repository;

import com.marketplace.catalog.entity.Category;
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
public interface CategoryRepository extends JpaRepository<Category, UUID> {

    Optional<Category> findBySlug(String slug);

    List<Category> findByParentId(UUID parentId);

    List<Category> findByParentIdIsNull();

    @Query("SELECT c FROM Category c WHERE c.isActive = true AND c.parentId IS NULL ORDER BY c.sortOrder ASC, c.name ASC")
    List<Category> findRootCategories();

    @Query("SELECT c FROM Category c WHERE c.isActive = true AND c.parentId = :parentId ORDER BY c.sortOrder ASC, c.name ASC")
    List<Category> findActiveChildrenByParentId(@Param("parentId") UUID parentId);

    Page<Category> findByIsActiveTrue(Pageable pageable);

    List<Category> findByIsActiveTrueOrderBySortOrderAscNameAsc();

    boolean existsBySlug(String slug);

    boolean existsBySlugAndIdNot(String slug, UUID id);

    @Query("SELECT c FROM Category c WHERE c.isActive = true AND (c.name ILIKE %:search% OR c.description ILIKE %:search%) ORDER BY c.sortOrder ASC, c.name ASC")
    List<Category> searchActiveCategories(@Param("search") String search);
}