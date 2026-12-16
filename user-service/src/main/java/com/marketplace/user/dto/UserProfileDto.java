package com.marketplace.user.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.marketplace.user.entity.UserProfile;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserProfileDto {

    private UUID id;
    private UUID userId;

    @Size(max = 100)
    private String displayName;

    @Size(max = 500)
    private String avatarUrl;

    @Size(max = 1000)
    private String bio;

    @Size(max = 30)
    private String phoneNumber;

    private LocalDate dateOfBirth;

    private UserProfile.Gender gender;

    @Size(max = 255)
    private String website;

    private String socialLinks;

    private Boolean isPublic;
    private Boolean showEmail;
    private Boolean showPhone;

    public static UserProfileDto fromEntity(UserProfile profile) {
        if (profile == null) return null;
        return UserProfileDto.builder()
                .id(profile.getId())
                .userId(profile.getUserId())
                .displayName(profile.getDisplayName())
                .avatarUrl(profile.getAvatarUrl())
                .bio(profile.getBio())
                .phoneNumber(profile.getPhoneNumber())
                .dateOfBirth(profile.getDateOfBirth())
                .gender(profile.getGender())
                .website(profile.getWebsite())
                .socialLinks(profile.getSocialLinks())
                .isPublic(profile.getIsPublic())
                .showEmail(profile.getShowEmail())
                .showPhone(profile.getShowPhone())
                .build();
    }
}