package com.marketplace.catalog.service;

import com.marketplace.catalog.dto.BrandDto;
import com.marketplace.catalog.entity.Brand;
import com.marketplace.catalog.exception.BrandNotFoundException;
import com.marketplace.catalog.exception.DuplicateBrandSlugException;
import com.marketplace.catalog.mapper.BrandMapper;
import com.marketplace.catalog.repository.BrandRepository;
import com.marketplace.common.dto.PageResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class BrandService {

    private final BrandRepository brandRepository;
    private final BrandMapper brandMapper;

    @Cacheable(value = "brands", key = "'all-active'")
    public List<BrandDto> getAllActiveBrands() {
        log.debug("Fetching all active brands");
        return brandRepository.findByIsActiveTrueOrderBySortOrderAscNameAsc().stream()
                .map(brandMapper::toDto)
                .collect(Collectors.toList());
    }

    public PageResponse<BrandDto> getAllBrands(Pageable pageable) {
        log.debug("Fetching all brands with pagination: {}", pageable);
        Page<Brand> page = brandRepository.findByIsActiveTrue(pageable);
        return PageResponse.of(page.map(brandMapper::toDto));
    }

    @Cacheable(value = "brands", key = "#id")
    public BrandDto getBrandById(UUID id) {
        log.debug("Fetching brand by id: {}", id);
        Brand brand = brandRepository.findById(id)
                .orElseThrow(() -> new BrandNotFoundException("Brand not found with id: " + id));
        return brandMapper.toDto(brand);
    }

    @Cacheable(value = "brands", key = "'slug-' + #slug")
    public BrandDto getBrandBySlug(String slug) {
        log.debug("Fetching brand by slug: {}", slug);
        Brand brand = brandRepository.findBySlug(slug)
                .orElseThrow(() -> new BrandNotFoundException("Brand not found with slug: " + slug));
        return brandMapper.toDto(brand);
    }

    @Transactional
    @CacheEvict(value = "brands", allEntries = true)
    public BrandDto createBrand(BrandDto brandDto, UUID createdBy) {
        log.info("Creating new brand: {}", brandDto.getName());

        if (brandRepository.existsBySlug(brandDto.getSlug())) {
            throw new DuplicateBrandSlugException("Brand with slug '" + brandDto.getSlug() + "' already exists");
        }

        Brand brand = brandMapper.toEntity(brandDto);
        brand.setCreatedBy(createdBy);
        brand.setUpdatedBy(createdBy);

        Brand saved = brandRepository.save(brand);
        log.info("Created brand with id: {}", saved.getId());
        return brandMapper.toDto(saved);
    }

    @Transactional
    @CacheEvict(value = "brands", allEntries = true)
    public BrandDto updateBrand(UUID id, BrandDto brandDto, UUID updatedBy) {
        log.info("Updating brand: {}", id);

        Brand brand = brandRepository.findById(id)
                .orElseThrow(() -> new BrandNotFoundException("Brand not found with id: " + id));

        if (!brand.getSlug().equals(brandDto.getSlug()) && brandRepository.existsBySlug(brandDto.getSlug())) {
            throw new DuplicateBrandSlugException("Brand with slug '" + brandDto.getSlug() + "' already exists");
        }

        brandMapper.updateEntity(brand, brandDto);
        brand.setUpdatedBy(updatedBy);

        Brand saved = brandRepository.save(brand);
        log.info("Updated brand: {}", id);
        return brandMapper.toDto(saved);
    }

    @Transactional
    @CacheEvict(value = "brands", allEntries = true)
    public void deleteBrand(UUID id) {
        log.info("Deleting brand: {}", id);

        Brand brand = brandRepository.findById(id)
                .orElseThrow(() -> new BrandNotFoundException("Brand not found with id: " + id));

        brandRepository.delete(brand);
        log.info("Deleted brand: {}", id);
    }

    @Transactional
    @CacheEvict(value = "brands", allEntries = true)
    public BrandDto toggleActiveStatus(UUID id, UUID updatedBy) {
        log.info("Toggling active status for brand: {}", id);

        Brand brand = brandRepository.findById(id)
                .orElseThrow(() -> new BrandNotFoundException("Brand not found with id: " + id));

        brand.setIsActive(!brand.getIsActive());
        brand.setUpdatedBy(updatedBy);

        Brand saved = brandRepository.save(brand);
        log.info("Toggled active status for brand: {} to {}", id, saved.getIsActive());
        return brandMapper.toDto(saved);
    }

    public List<BrandDto> searchBrands(String search) {
        log.debug("Searching brands with term: {}", search);
        return brandRepository.searchActiveBrands(search).stream()
                .map(brandMapper::toDto)
                .collect(Collectors.toList());
    }
}