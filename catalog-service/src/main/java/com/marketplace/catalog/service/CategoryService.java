package com.marketplace.catalog.service;

import com.marketplace.catalog.dto.CategoryDto;
import com.marketplace.catalog.dto.CategoryTreeDto;
import com.marketplace.catalog.entity.Category;
import com.marketplace.catalog.exception.CategoryNotFoundException;
import com.marketplace.catalog.exception.DuplicateCategorySlugException;
import com.marketplace.catalog.mapper.CategoryMapper;
import com.marketplace.catalog.repository.CategoryRepository;
import com.marketplace.common.dto.PageResponse;
import com.marketplace.common.exception.BusinessRuleViolationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Cacheable(value = "categories", key = "'all-root'")
    public List<CategoryTreeDto> getCategoryTree() {
        log.debug("Building full category tree from active categories");
        List<Category> active = categoryRepository.findByIsActiveTrueOrderBySortOrderAscNameAsc();

        // Group active categories by their parent id (null key = root).
        Map<UUID, List<Category>> byParentId = new HashMap<>();
        for (Category category : active) {
            UUID parentId = category.getParent() != null ? category.getParent().getId() : null;
            byParentId.computeIfAbsent(parentId, k -> new ArrayList<>()).add(category);
        }

        List<Category> roots = byParentId.getOrDefault(null, List.of());
        return roots.stream()
                .map(root -> buildNode(root, byParentId))
                .collect(Collectors.toList());
    }

    private CategoryTreeDto buildNode(Category category, Map<UUID, List<Category>> byParentId) {
        CategoryTreeDto node = categoryMapper.toTreeDto(category);
        List<Category> children = byParentId.getOrDefault(category.getId(), List.of());
        node.setChildren(children.stream()
                .map(child -> buildNode(child, byParentId))
                .collect(Collectors.toList()));
        return node;
    }

    @Cacheable(value = "categories", key = "'children-' + #parentId")
    public List<CategoryDto> getChildrenCategories(UUID parentId) {
        log.debug("Fetching children categories for parent: {}", parentId);
        return categoryRepository.findActiveChildrenByParentId(parentId).stream()
                .map(categoryMapper::toDto)
                .collect(Collectors.toList());
    }

    @Cacheable(value = "categories", key = "#id")
    public CategoryDto getCategoryById(UUID id) {
        log.debug("Fetching category by id: {}", id);
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException("Category not found with id: " + id));
        return categoryMapper.toDto(category);
    }

    @Cacheable(value = "categories", key = "'slug-' + #slug")
    public CategoryDto getCategoryBySlug(String slug) {
        log.debug("Fetching category by slug: {}", slug);
        Category category = categoryRepository.findBySlug(slug)
                .orElseThrow(() -> new CategoryNotFoundException("Category not found with slug: " + slug));
        return categoryMapper.toDto(category);
    }

    public PageResponse<CategoryDto> getAllCategories(Pageable pageable) {
        log.debug("Fetching all categories with pagination: {}", pageable);
        Page<Category> page = categoryRepository.findByIsActiveTrue(pageable);
        return PageResponse.of(page.map(categoryMapper::toDto));
    }

    public List<CategoryDto> getAllActiveCategories() {
        log.debug("Fetching all active categories");
        return categoryRepository.findByIsActiveTrueOrderBySortOrderAscNameAsc().stream()
                .map(categoryMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    @CacheEvict(value = "categories", allEntries = true)
    public CategoryDto createCategory(CategoryDto categoryDto, UUID createdBy) {
        log.info("Creating new category: {}", categoryDto.getName());

        if (categoryRepository.existsBySlug(categoryDto.getSlug())) {
            throw new DuplicateCategorySlugException("Category with slug '" + categoryDto.getSlug() + "' already exists");
        }

        Category category = categoryMapper.toEntity(categoryDto);
        category.setCreatedBy(createdBy);
        category.setUpdatedBy(createdBy);

        Category saved = categoryRepository.save(category);
        log.info("Created category with id: {}", saved.getId());
        return categoryMapper.toDto(saved);
    }

    @Transactional
    @CacheEvict(value = "categories", allEntries = true)
    public CategoryDto updateCategory(UUID id, CategoryDto categoryDto, UUID updatedBy) {
        log.info("Updating category: {}", id);

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException("Category not found with id: " + id));

        if (!category.getSlug().equals(categoryDto.getSlug()) && categoryRepository.existsBySlug(categoryDto.getSlug())) {
            throw new DuplicateCategorySlugException("Category with slug '" + categoryDto.getSlug() + "' already exists");
        }

        categoryMapper.updateEntity(category, categoryDto);
        category.setUpdatedBy(updatedBy);

        Category saved = categoryRepository.save(category);
        log.info("Updated category: {}", id);
        return categoryMapper.toDto(saved);
    }

    @Transactional
    @CacheEvict(value = "categories", allEntries = true)
    public void deleteCategory(UUID id) {
        log.info("Deleting category: {}", id);

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException("Category not found with id: " + id));

        // Check if category has children
        List<Category> children = categoryRepository.findByParentId(id);
        if (!children.isEmpty()) {
            throw new BusinessRuleViolationException(
                    "Cannot delete category with child categories. Delete children first.");
        }

        categoryRepository.delete(category);
        log.info("Deleted category: {}", id);
    }

    @Transactional
    @CacheEvict(value = "categories", allEntries = true)
    public CategoryDto toggleActiveStatus(UUID id, UUID updatedBy) {
        log.info("Toggling active status for category: {}", id);

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException("Category not found with id: " + id));

        category.setIsActive(!category.getIsActive());
        category.setUpdatedBy(updatedBy);

        Category saved = categoryRepository.save(category);
        log.info("Toggled active status for category: {} to {}", id, saved.getIsActive());
        return categoryMapper.toDto(saved);
    }

    public List<CategoryDto> searchCategories(String search) {
        log.debug("Searching categories with term: {}", search);
        return categoryRepository.searchActiveCategories(search).stream()
                .map(categoryMapper::toDto)
                .collect(Collectors.toList());
    }
}