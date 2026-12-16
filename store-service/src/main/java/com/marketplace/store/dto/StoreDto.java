package com.marketplace.store.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.marketplace.store.entity.Store;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class StoreDto {

    private UUID id;
    private UUID ownerId;

    @NotBlank
    @Size(max = 200)
    private String name;

    @Size(max = 250)
    private String slug;

    @Size(max = 5000)
    private String description;

    @Size(max = 500)
    private String logoUrl;

    @Size(max = 500)
    private String bannerUrl;

    @Email
    @Size(max = 255)
    private String email;

    @Size(max = 30)
    private String phone;

    @Size(max = 255)
    private String website;

    @Size(max = 255)
    private String addressLine1;

    @Size(max = 255)
    private String addressLine2;

    @Size(max = 100)
    private String city;

    @Size(max = 100)
    private String stateProvince;

    @Size(max = 20)
    private String postalCode;

    @Size(max = 100)
    private String country;

    @Size(min = 2, max = 2)
    private String countryCode;

    private Store.StoreStatus status;
    private Boolean isActive;
    private BigDecimal commissionRate;
    private BigDecimal ratingAverage;
    private Integer ratingCount;
    private Long totalSales;
    private Integer totalProducts;
    private Integer followersCount;

    private String settings;
    private String socialLinks;

    private String rejectionReason;
    private LocalDateTime approvedAt;
    private UUID approvedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static StoreDto fromEntity(Store store) {
        if (store == null) return null;
        return StoreDto.builder()
                .id(store.getId())
                .ownerId(store.getOwnerId())
                .name(store.getName())
                .slug(store.getSlug())
                .description(store.getDescription())
                .logoUrl(store.getLogoUrl())
                .bannerUrl(store.getBannerUrl())
                .email(store.getEmail())
                .phone(store.getPhone())
                .website(store.getWebsite())
                .addressLine1(store.getAddressLine1())
                .addressLine2(store.getAddressLine2())
                .city(store.getCity())
                .stateProvince(store.getStateProvince())
                .postalCode(store.getPostalCode())
                .country(store.getCountry())
                .countryCode(store.getCountryCode())
                .status(store.getStatus())
                .isActive(store.getIsActive())
                .commissionRate(store.getCommissionRate())
                .ratingAverage(store.getRatingAverage())
                .ratingCount(store.getRatingCount())
                .totalSales(store.getTotalSales())
                .totalProducts(store.getTotalProducts())
                .followersCount(store.getFollowersCount())
                .settings(store.getSettings())
                .socialLinks(store.getSocialLinks())
                .rejectionReason(store.getRejectionReason())
                .approvedAt(store.getApprovedAt())
                .approvedBy(store.getApprovedBy())
                .createdAt(store.getCreatedAt())
                .updatedAt(store.getUpdatedAt())
                .build();
    }
}