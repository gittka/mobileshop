package com.marketplace.user.service;

import com.marketplace.common.exception.ResourceNotFoundException;
import com.marketplace.user.dto.UserPreferencesDto;
import com.marketplace.user.entity.UserPreferences;
import com.marketplace.user.repository.UserPreferencesRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserPreferencesService {

    private final UserPreferencesRepository preferencesRepository;

    public UserPreferencesDto getPreferences(UUID userId) {
        UserPreferences prefs = preferencesRepository.findByUserId(userId)
                .orElseGet(() -> createDefaultPreferences(userId));
        return UserPreferencesDto.fromEntity(prefs);
    }

    public UserPreferencesDto updatePreferences(UUID userId, UserPreferencesDto prefsDto) {
        UserPreferences prefs = preferencesRepository.findByUserId(userId)
                .orElse(UserPreferences.builder().userId(userId).build());

        // Update notification preferences
        if (prefsDto.getEmailNotifications() != null) prefs.setEmailNotifications(prefsDto.getEmailNotifications());
        if (prefsDto.getPushNotifications() != null) prefs.setPushNotifications(prefsDto.getPushNotifications());
        if (prefsDto.getSmsNotifications() != null) prefs.setSmsNotifications(prefsDto.getSmsNotifications());
        if (prefsDto.getMarketingEmails() != null) prefs.setMarketingEmails(prefsDto.getMarketingEmails());
        if (prefsDto.getOrderUpdates() != null) prefs.setOrderUpdates(prefsDto.getOrderUpdates());
        if (prefsDto.getPriceDropAlerts() != null) prefs.setPriceDropAlerts(prefsDto.getPriceDropAlerts());
        if (prefsDto.getNewArrivalAlerts() != null) prefs.setNewArrivalAlerts(prefsDto.getNewArrivalAlerts());
        if (prefsDto.getReviewReminders() != null) prefs.setReviewReminders(prefsDto.getReviewReminders());
        if (prefsDto.getMessageNotifications() != null) prefs.setMessageNotifications(prefsDto.getMessageNotifications());

        // Update display preferences
        if (prefsDto.getLanguage() != null) prefs.setLanguage(prefsDto.getLanguage());
        if (prefsDto.getCurrency() != null) prefs.setCurrency(prefsDto.getCurrency());
        if (prefsDto.getTimezone() != null) prefs.setTimezone(prefsDto.getTimezone());
        if (prefsDto.getDateFormat() != null) prefs.setDateFormat(prefsDto.getDateFormat());
        if (prefsDto.getTheme() != null) prefs.setTheme(prefsDto.getTheme());

        // Update privacy preferences
        if (prefsDto.getProfileVisibility() != null) prefs.setProfileVisibility(prefsDto.getProfileVisibility());
        if (prefsDto.getShowPurchaseHistory() != null) prefs.setShowPurchaseHistory(prefsDto.getShowPurchaseHistory());
        if (prefsDto.getShowReviews() != null) prefs.setShowReviews(prefsDto.getShowReviews());
        if (prefsDto.getAllowDataProcessing() != null) prefs.setAllowDataProcessing(prefsDto.getAllowDataProcessing());

        // Update shopping preferences
        if (prefsDto.getPreferredPaymentMethod() != null) prefs.setPreferredPaymentMethod(prefsDto.getPreferredPaymentMethod());
        if (prefsDto.getDefaultShippingAddressId() != null) prefs.setDefaultShippingAddressId(prefsDto.getDefaultShippingAddressId());
        if (prefsDto.getDefaultBillingAddressId() != null) prefs.setDefaultBillingAddressId(prefsDto.getDefaultBillingAddressId());
        if (prefsDto.getAutoApplyCoupons() != null) prefs.setAutoApplyCoupons(prefsDto.getAutoApplyCoupons());
        if (prefsDto.getSaveCart() != null) prefs.setSaveCart(prefsDto.getSaveCart());

        UserPreferences saved = preferencesRepository.save(prefs);
        log.info("User preferences updated for user: {}", userId);
        return UserPreferencesDto.fromEntity(saved);
    }

    public void resetToDefaults(UUID userId) {
        preferencesRepository.deleteByUserId(userId);
        UserPreferences defaults = createDefaultPreferences(userId);
        preferencesRepository.save(defaults);
        log.info("User preferences reset to defaults for user: {}", userId);
    }

    private UserPreferences createDefaultPreferences(UUID userId) {
        return UserPreferences.builder()
                .userId(userId)
                .emailNotifications(true)
                .pushNotifications(true)
                .smsNotifications(false)
                .marketingEmails(false)
                .orderUpdates(true)
                .priceDropAlerts(true)
                .newArrivalAlerts(false)
                .reviewReminders(true)
                .messageNotifications(true)
                .language("en")
                .currency("USD")
                .timezone("UTC")
                .dateFormat("MM/dd/yyyy")
                .theme("light")
                .profileVisibility("public")
                .showPurchaseHistory(false)
                .showReviews(true)
                .allowDataProcessing(true)
                .autoApplyCoupons(true)
                .saveCart(true)
                .build();
    }
}