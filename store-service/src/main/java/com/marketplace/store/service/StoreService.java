package com.marketplace.store.service;

import com.marketplace.common.exception.ResourceNotFoundException;
import com.marketplace.common.exception.ValidationException;
import com.marketplace.common.util.SlugGenerator;
import com.marketplace.store.dto.StoreDto;
import com.marketplace.store.entity.Store;
import com.marketplace.store.repository.StoreRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class StoreService {

    private final StoreRepository storeRepository;
    private final SlugGenerator slugGenerator;

    public StoreDto createStore(UUID ownerId, StoreDto storeDto) {
        // Check if user already has a store
        long existingCount = storeRepository.countByOwnerId(ownerId);
        if (existingCount > 0) {
            throw new ValidationException("User already has a store. Only one store per user is allowed.");
        }

        // Generate slug from name
        String slug = slugGenerator.generate(storeDto.getName());
        String originalSlug = slug;
        int counter = 1;
        while (storeRepository.existsBySlug(slug)) {
            slug = originalSlug + "-" + counter++;
        }

        Store store = Store.builder()
                .ownerId(ownerId)
                .name(storeDto.getName())
                .slug(slug)
                .description(storeDto.getDescription())
                .logoUrl(storeDto.getLogoUrl())
                .bannerUrl(storeDto.getBannerUrl())
                .email(storeDto.getEmail())
                .phone(storeDto.getPhone())
                .website(storeDto.getWebsite())
                .addressLine1(storeDto.getAddressLine1())
                .addressLine2(storeDto.getAddressLine2())
                .city(storeDto.getCity())
                .stateProvince(storeDto.getStateProvince())
                .postalCode(storeDto.getPostalCode())
                .country(storeDto.getCountry())
                .countryCode(storeDto.getCountryCode())
                .status(Store.StoreStatus.PENDING)
                .isActive(false)
                .commissionRate(storeDto.getCommissionRate() != null ? storeDto.getCommissionRate() : new java.math.BigDecimal("0.1000"))
                .settings(storeDto.getSettings())
                .socialLinks(storeDto.getSocialLinks())
                .build();

        Store saved = storeRepository.save(store);
        log.info("Store created: {} (owner: {})", saved.getId(), ownerId);
        return StoreDto.fromEntity(saved);
    }

    public StoreDto getStore(UUID storeId) {
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found: " + storeId));
        return StoreDto.fromEntity(store);
    }

    public StoreDto getStoreBySlug(String slug) {
        Store store = storeRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found with slug: " + slug));
        return StoreDto.fromEntity(store);
    }

    public Page<StoreDto> getUserStores(UUID ownerId, Pageable pageable) {
        return storeRepository.findByOwnerId(ownerId, pageable).map(StoreDto::fromEntity);
    }

    public StoreDto updateStore(UUID storeId, UUID ownerId, StoreDto storeDto) {
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found: " + storeId));

        if (!store.getOwnerId().equals(ownerId)) {
            throw new ResourceNotFoundException("Store not found for user: " + ownerId);
        }

        String originalName = store.getName();

        store.setName(storeDto.getName());
        store.setDescription(storeDto.getDescription());
        store.setLogoUrl(storeDto.getLogoUrl());
        store.setBannerUrl(storeDto.getBannerUrl());
        store.setEmail(storeDto.getEmail());
        store.setPhone(storeDto.getPhone());
        store.setWebsite(storeDto.getWebsite());
        store.setAddressLine1(storeDto.getAddressLine1());
        store.setAddressLine2(storeDto.getAddressLine2());
        store.setCity(storeDto.getCity());
        store.setStateProvince(storeDto.getStateProvince());
        store.setPostalCode(storeDto.getPostalCode());
        store.setCountry(storeDto.getCountry());
        store.setCountryCode(storeDto.getCountryCode());
        store.setSettings(storeDto.getSettings());
        store.setSocialLinks(storeDto.getSocialLinks());

        // If name changed, update slug
        if (originalName != null && !originalName.equals(storeDto.getName())) {
            String newSlug = slugGenerator.generate(storeDto.getName());
            String originalSlug = newSlug;
            int counter = 1;
            while (storeRepository.existsBySlug(newSlug) && !newSlug.equals(store.getSlug())) {
                newSlug = originalSlug + "-" + counter++;
            }
            store.setSlug(newSlug);
        }

        Store saved = storeRepository.save(store);
        log.info("Store updated: {}", storeId);
        return StoreDto.fromEntity(saved);
    }

    public void deleteStore(UUID storeId, UUID ownerId) {
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found: " + storeId));

        if (!store.getOwnerId().equals(ownerId)) {
            throw new ResourceNotFoundException("Store not found for user: " + ownerId);
        }

        storeRepository.delete(store);
        log.info("Store deleted: {}", storeId);
    }

    // Admin methods
    public Page<StoreDto> getAllStores(Pageable pageable) {
        return storeRepository.findAll(pageable).map(StoreDto::fromEntity);
    }

    public Page<StoreDto> getStoresByStatus(Store.StoreStatus status, Pageable pageable) {
        return storeRepository.findByStatus(status, pageable).map(StoreDto::fromEntity);
    }

    public StoreDto approveStore(UUID storeId, UUID adminId) {
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found: " + storeId));

        store.setStatus(Store.StoreStatus.ACTIVE);
        store.setIsActive(true);
        store.setApprovedAt(java.time.LocalDateTime.now());
        store.setApprovedBy(adminId);

        Store saved = storeRepository.save(store);
        log.info("Store approved: {} by admin: {}", storeId, adminId);
        return StoreDto.fromEntity(saved);
    }

    public StoreDto rejectStore(UUID storeId, UUID adminId, String reason) {
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found: " + storeId));

        store.setStatus(Store.StoreStatus.REJECTED);
        store.setIsActive(false);
        store.setRejectionReason(reason);

        Store saved = storeRepository.save(store);
        log.info("Store rejected: {} by admin: {}", storeId, adminId);
        return StoreDto.fromEntity(saved);
    }

    public StoreDto suspendStore(UUID storeId, UUID adminId) {
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found: " + storeId));

        store.setStatus(Store.StoreStatus.SUSPENDED);
        store.setIsActive(false);

        Store saved = storeRepository.save(store);
        log.info("Store suspended: {} by admin: {}", storeId, adminId);
        return StoreDto.fromEntity(saved);
    }

    public StoreDto activateStore(UUID storeId, UUID adminId) {
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found: " + storeId));

        store.setStatus(Store.StoreStatus.ACTIVE);
        store.setIsActive(true);

        Store saved = storeRepository.save(store);
        log.info("Store activated: {} by admin: {}", storeId, adminId);
        return StoreDto.fromEntity(saved);
    }

    // Public methods
    public Page<StoreDto> searchActiveStores(String query, Pageable pageable) {
        return storeRepository.searchActiveStores(query, pageable).map(StoreDto::fromEntity);
    }

    public Page<StoreDto> getTopRatedStores(Pageable pageable) {
        return storeRepository.findTopRatedStores(pageable).map(StoreDto::fromEntity);
    }

    public Page<StoreDto> getTopSellingStores(Pageable pageable) {
        return storeRepository.findTopSellingStores(pageable).map(StoreDto::fromEntity);
    }

    public Page<StoreDto> getNewestStores(Pageable pageable) {
        return storeRepository.findNewestStores(pageable).map(StoreDto::fromEntity);
    }

    public Page<StoreDto> getActiveStores(Pageable pageable) {
        return storeRepository.findByIsActiveTrueOrderByRatingAverageDescTotalSalesDesc(pageable).map(StoreDto::fromEntity);
    }

    public void incrementTotalSales(UUID storeId) {
        storeRepository.findById(storeId).ifPresent(store -> {
            store.setTotalSales(store.getTotalSales() + 1);
            storeRepository.save(store);
        });
    }

    public void incrementTotalProducts(UUID storeId) {
        storeRepository.findById(storeId).ifPresent(store -> {
            store.setTotalProducts(store.getTotalProducts() + 1);
            storeRepository.save(store);
        });
    }

    public void decrementTotalProducts(UUID storeId) {
        storeRepository.findById(storeId).ifPresent(store -> {
            store.setTotalProducts(Math.max(0, store.getTotalProducts() - 1));
            storeRepository.save(store);
        });
    }

    public void updateRating(UUID storeId, double newRating, int newRatingCount) {
        storeRepository.findById(storeId).ifPresent(store -> {
            store.setRatingAverage(java.math.BigDecimal.valueOf(newRating).setScale(2, java.math.RoundingMode.HALF_UP));
            store.setRatingCount(newRatingCount);
            storeRepository.save(store);
        });
    }

    public void incrementFollowers(UUID storeId) {
        storeRepository.findById(storeId).ifPresent(store -> {
            store.setFollowersCount(store.getFollowersCount() + 1);
            storeRepository.save(store);
        });
    }

    public void decrementFollowers(UUID storeId) {
        storeRepository.findById(storeId).ifPresent(store -> {
            store.setFollowersCount(Math.max(0, store.getFollowersCount() - 1));
            storeRepository.save(store);
        });
    }
}