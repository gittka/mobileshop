package com.marketplace.user.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.marketplace.user.entity.UserPreferences;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserPreferencesDto {

    private UUID id;
    private UUID userId;

    // Notification preferences
    private Boolean emailNotifications;
    private Boolean pushNotifications;
    private Boolean smsNotifications;
    private Boolean marketingEmails;
    private Boolean orderUpdates;
    private Boolean priceDropAlerts;
    private Boolean newArrivalAlerts;
    private Boolean reviewReminders;
    private Boolean messageNotifications;

    // Display preferences
    @Size(max = 10)
    private String language;

    @Size(max = 3)
    private String currency;

    @Size(max = 50)
    private String timezone;

    @Size(max = 20)
    private String dateFormat;

    @Size(max = 20)
    private String theme;

    // Privacy preferences
    @Size(max = 20)
    private String profileVisibility;

    private Boolean showPurchaseHistory;
    private Boolean showReviews;
    private Boolean allowDataProcessing;

    // Shopping preferences
    @Size(max = 50)
    private String preferredPaymentMethod;

    private UUID defaultShippingAddressId;
    private UUID defaultBillingAddressId;
    private Boolean autoApplyCoupons;
    private Boolean saveCart;

    public static UserPreferencesDto fromEntity(UserPreferences prefs) {
        if (prefs == null) return null;
        return UserPreferencesDto.builder()
                .id(prefs.getId())
                .userId(prefs.getUserId())
                .emailNotifications(prefs.getEmailNotifications())
                .pushNotifications(prefs.getPushNotifications())
                .smsNotifications(prefs.getSmsNotifications())
                .marketingEmails(prefs.getMarketingEmails())
                .orderUpdates(prefs.getOrderUpdates())
                .priceDropAlerts(prefs.getPriceDropAlerts())
                .newArrivalAlerts(prefs.getNewArrivalAlerts())
                .reviewReminders(prefs.getReviewReminders())
                .messageNotifications(prefs.getMessageNotifications())
                .language(prefs.getLanguage())
                .currency(prefs.getCurrency())
                .timezone(prefs.getTimezone())
                .dateFormat(prefs.getDateFormat())
                .theme(prefs.getTheme())
                .profileVisibility(prefs.getProfileVisibility())
                .showPurchaseHistory(prefs.getShowPurchaseHistory())
                .showReviews(prefs.getShowReviews())
                .allowDataProcessing(prefs.getAllowDataProcessing())
                .preferredPaymentMethod(prefs.getPreferredPaymentMethod())
                .defaultShippingAddressId(prefs.getDefaultShippingAddressId())
                .defaultBillingAddressId(prefs.getDefaultBillingAddressId())
                .autoApplyCoupons(prefs.getAutoApplyCoupons())
                .saveCart(prefs.getSaveCart())
                .build();
    }
}