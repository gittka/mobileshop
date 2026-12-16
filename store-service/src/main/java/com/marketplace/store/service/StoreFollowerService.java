package com.marketplace.store.service;

import com.marketplace.common.exception.ResourceNotFoundException;
import com.marketplace.store.entity.StoreFollower;
import com.marketplace.store.repository.StoreFollowerRepository;
import com.marketplace.store.repository.StoreRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class StoreFollowerService {

    private final StoreFollowerRepository followerRepository;
    private final StoreRepository storeRepository;

    public void followStore(UUID storeId, UUID userId) {
        // Verify store exists
        storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found: " + storeId));

        // Check if already following
        if (followerRepository.existsByStoreIdAndUserId(storeId, userId)) {
            return; // Already following, idempotent
        }

        StoreFollower follower = StoreFollower.builder()
                .storeId(storeId)
                .userId(userId)
                .build();

        followerRepository.save(follower);

        // Increment followers count
        storeRepository.findById(storeId).ifPresent(store -> {
            store.setFollowersCount(store.getFollowersCount() + 1);
            storeRepository.save(store);
        });

        log.info("User {} followed store {}", userId, storeId);
    }

    public void unfollowStore(UUID storeId, UUID userId) {
        boolean existed = followerRepository.existsByStoreIdAndUserId(storeId, userId);
        if (!existed) {
            return; // Not following, idempotent
        }

        followerRepository.deleteByStoreIdAndUserId(storeId, userId);

        // Decrement followers count
        storeRepository.findById(storeId).ifPresent(store -> {
            store.setFollowersCount(Math.max(0, store.getFollowersCount() - 1));
            storeRepository.save(store);
        });

        log.info("User {} unfollowed store {}", userId, storeId);
    }

    public boolean isFollowing(UUID storeId, UUID userId) {
        return followerRepository.existsByStoreIdAndUserId(storeId, userId);
    }

    public long getFollowersCount(UUID storeId) {
        return followerRepository.countByStoreId(storeId);
    }

    public long getFollowingCount(UUID userId) {
        return followerRepository.countByUserId(userId);
    }
}