package com.marketplace.user.service;

import com.marketplace.common.exception.ResourceNotFoundException;
import com.marketplace.user.dto.UserProfileDto;
import com.marketplace.user.entity.UserProfile;
import com.marketplace.user.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserProfileService {

    private final UserProfileRepository userProfileRepository;

    public UserProfileDto getProfile(UUID userId) {
        UserProfile profile = userProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User profile not found for user: " + userId));
        return UserProfileDto.fromEntity(profile);
    }

    public UserProfileDto createOrUpdateProfile(UUID userId, UserProfileDto profileDto) {
        UserProfile profile = userProfileRepository.findByUserId(userId)
                .orElse(UserProfile.builder().userId(userId).build());

        profile.setDisplayName(profileDto.getDisplayName());
        profile.setAvatarUrl(profileDto.getAvatarUrl());
        profile.setBio(profileDto.getBio());
        profile.setPhoneNumber(profileDto.getPhoneNumber());
        profile.setDateOfBirth(profileDto.getDateOfBirth());
        profile.setGender(profileDto.getGender());
        profile.setWebsite(profileDto.getWebsite());
        profile.setSocialLinks(profileDto.getSocialLinks());
        profile.setIsPublic(profileDto.getIsPublic() != null ? profileDto.getIsPublic() : profile.getIsPublic());
        profile.setShowEmail(profileDto.getShowEmail() != null ? profileDto.getShowEmail() : profile.getShowEmail());
        profile.setShowPhone(profileDto.getShowPhone() != null ? profileDto.getShowPhone() : profile.getShowPhone());

        UserProfile saved = userProfileRepository.save(profile);
        log.info("User profile saved for user: {}", userId);
        return UserProfileDto.fromEntity(saved);
    }

    public void deleteProfile(UUID userId) {
        userProfileRepository.deleteByUserId(userId);
        log.info("User profile deleted for user: {}", userId);
    }

    public boolean existsByUserId(UUID userId) {
        return userProfileRepository.existsByUserId(userId);
    }
}