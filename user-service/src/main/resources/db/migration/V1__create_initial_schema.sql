-- User Service Initial Schema
-- Version 1.0.0

-- ===========================================
-- USER_PROFILES TABLE
-- ===========================================

CREATE TABLE user_profiles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL UNIQUE,
    display_name VARCHAR(100),
    avatar_url VARCHAR(500),
    bio VARCHAR(1000),
    phone_number VARCHAR(30),
    date_of_birth DATE,
    gender VARCHAR(20) CHECK (gender IN ('MALE', 'FEMALE', 'OTHER', 'PREFER_NOT_TO_SAY')),
    website VARCHAR(255),
    social_links JSONB,
    is_public BOOLEAN NOT NULL DEFAULT true,
    show_email BOOLEAN NOT NULL DEFAULT false,
    show_phone BOOLEAN NOT NULL DEFAULT false,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_user_profile_user_id ON user_profiles(user_id);
CREATE INDEX idx_user_profile_display_name ON user_profiles(display_name);

-- ===========================================
-- ADDRESSES TABLE
-- ===========================================

CREATE TABLE addresses (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    address_type VARCHAR(20) NOT NULL DEFAULT 'SHIPPING' CHECK (address_type IN ('SHIPPING', 'BILLING', 'BOTH')),
    label VARCHAR(50),
    full_name VARCHAR(100) NOT NULL,
    phone_number VARCHAR(30),
    address_line1 VARCHAR(255) NOT NULL,
    address_line2 VARCHAR(255),
    city VARCHAR(100) NOT NULL,
    state_province VARCHAR(100) NOT NULL,
    postal_code VARCHAR(20) NOT NULL,
    country VARCHAR(100) NOT NULL,
    country_code VARCHAR(2),
    is_default BOOLEAN NOT NULL DEFAULT false,
    instructions VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_address_user_id ON addresses(user_id);
CREATE INDEX idx_address_is_default ON addresses(user_id, is_default, address_type);

-- ===========================================
-- USER_PREFERENCES TABLE
-- ===========================================

CREATE TABLE user_preferences (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL UNIQUE,
    -- Notification preferences
    email_notifications BOOLEAN NOT NULL DEFAULT true,
    push_notifications BOOLEAN NOT NULL DEFAULT true,
    sms_notifications BOOLEAN NOT NULL DEFAULT false,
    marketing_emails BOOLEAN NOT NULL DEFAULT false,
    order_updates BOOLEAN NOT NULL DEFAULT true,
    price_drop_alerts BOOLEAN NOT NULL DEFAULT true,
    new_arrival_alerts BOOLEAN NOT NULL DEFAULT false,
    review_reminders BOOLEAN NOT NULL DEFAULT true,
    message_notifications BOOLEAN NOT NULL DEFAULT true,
    -- Display preferences
    language VARCHAR(10) NOT NULL DEFAULT 'en',
    currency VARCHAR(3) NOT NULL DEFAULT 'USD',
    timezone VARCHAR(50) NOT NULL DEFAULT 'UTC',
    date_format VARCHAR(20) NOT NULL DEFAULT 'MM/dd/yyyy',
    theme VARCHAR(20) NOT NULL DEFAULT 'light',
    -- Privacy preferences
    profile_visibility VARCHAR(20) NOT NULL DEFAULT 'public',
    show_purchase_history BOOLEAN NOT NULL DEFAULT false,
    show_reviews BOOLEAN NOT NULL DEFAULT true,
    allow_data_processing BOOLEAN NOT NULL DEFAULT true,
    -- Shopping preferences
    preferred_payment_method VARCHAR(50),
    default_shipping_address_id UUID,
    default_billing_address_id UUID,
    auto_apply_coupons BOOLEAN NOT NULL DEFAULT true,
    save_cart BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_user_preferences_user_id ON user_preferences(user_id);

-- ===========================================
-- TRIGGERS FOR UPDATED_AT
-- ===========================================

CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_user_profiles_updated_at
    BEFORE UPDATE ON user_profiles
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_addresses_updated_at
    BEFORE UPDATE ON addresses
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_user_preferences_updated_at
    BEFORE UPDATE ON user_preferences
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();