package com.marketplace.user.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "user_preferences", indexes = {
        @Index(name = "idx_user_preferences_user_id", columnList = "user_id", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPreferences {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false, unique = true)
    private UUID userId;

    // Notification preferences
    @Builder.Default
    @Column(name = "email_notifications", nullable = false)
    private Boolean emailNotifications = true;

    @Builder.Default
    @Column(name = "push_notifications", nullable = false)
    private Boolean pushNotifications = true;

    @Builder.Default
    @Column(name = "sms_notifications", nullable = false)
    private Boolean smsNotifications = false;

    @Builder.Default
    @Column(name = "marketing_emails", nullable = false)
    private Boolean marketingEmails = false;

    @Builder.Default
    @Column(name = "order_updates", nullable = false)
    private Boolean orderUpdates = true;

    @Builder.Default
    @Column(name = "price_drop_alerts", nullable = false)
    private Boolean priceDropAlerts = true;

    @Builder.Default
    @Column(name = "new_arrival_alerts", nullable = false)
    private Boolean newArrivalAlerts = false;

    @Builder.Default
    @Column(name = "review_reminders", nullable = false)
    private Boolean reviewReminders = true;

    @Builder.Default
    @Column(name = "message_notifications", nullable = false)
    private Boolean messageNotifications = true;

    // Display preferences
    @Builder.Default
    @Column(name = "language", length = 10)
    private String language = "en";

    @Builder.Default
    @Column(name = "currency", length = 3)
    private String currency = "USD";

    @Builder.Default
    @Column(name = "timezone", length = 50)
    private String timezone = "UTC";

    @Builder.Default
    @Column(name = "date_format", length = 20)
    private String dateFormat = "MM/dd/yyyy";

    @Builder.Default
    @Column(name = "theme", length = 20)
    private String theme = "light";

    // Privacy preferences
    @Builder.Default
    @Column(name = "profile_visibility", length = 20)
    private String profileVisibility = "public";

    @Builder.Default
    @Column(name = "show_purchase_history", nullable = false)
    private Boolean showPurchaseHistory = false;

    @Builder.Default
    @Column(name = "show_reviews", nullable = false)
    private Boolean showReviews = true;

    @Builder.Default
    @Column(name = "allow_data_processing", nullable = false)
    private Boolean allowDataProcessing = true;

    // Shopping preferences
    @Column(name = "preferred_payment_method", length = 50)
    private String preferredPaymentMethod;

    @Column(name = "default_shipping_address_id")
    private UUID defaultShippingAddressId;

    @Column(name = "default_billing_address_id")
    private UUID defaultBillingAddressId;

    @Builder.Default
    @Column(name = "auto_apply_coupons", nullable = false)
    private Boolean autoApplyCoupons = true;

    @Builder.Default
    @Column(name = "save_cart", nullable = false)
    private Boolean saveCart = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Version
    private Long version;
}