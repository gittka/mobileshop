-- Store Service Database Schema
-- Version 1: Initial schema creation

-- Enable UUID extension
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- ==================== STORES TABLE ====================
CREATE TABLE stores (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    owner_id UUID NOT NULL,
    name VARCHAR(255) NOT NULL,
    slug VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    logo_url VARCHAR(500),
    banner_url VARCHAR(500),
    email VARCHAR(255),
    phone VARCHAR(50),
    website VARCHAR(255),
    address_line1 VARCHAR(255),
    address_line2 VARCHAR(255),
    city VARCHAR(100),
    state_province VARCHAR(100),
    postal_code VARCHAR(20),
    country VARCHAR(100) DEFAULT 'US',
    country_code VARCHAR(2) DEFAULT 'US',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    is_active BOOLEAN NOT NULL DEFAULT FALSE,
    commission_rate DECIMAL(5,4) NOT NULL DEFAULT 0.1000,
    total_products INT NOT NULL DEFAULT 0,
    total_sales BIGINT NOT NULL DEFAULT 0,
    rating_average DECIMAL(3,2) NOT NULL DEFAULT 0.00,
    rating_count INT NOT NULL DEFAULT 0,
    followers_count INT NOT NULL DEFAULT 0,
    settings JSONB,
    social_links JSONB,
    rejection_reason TEXT,
    approved_at TIMESTAMP,
    approved_by UUID,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_stores_owner_id ON stores(owner_id);
CREATE INDEX idx_stores_slug ON stores(slug);
CREATE INDEX idx_stores_status ON stores(status);
CREATE INDEX idx_stores_is_active ON stores(is_active);
CREATE INDEX idx_stores_rating ON stores(rating_average DESC, rating_count DESC);
CREATE INDEX idx_stores_sales ON stores(total_sales DESC);
CREATE INDEX idx_stores_created ON stores(created_at DESC);

-- ==================== STORE STAFF TABLE ====================
CREATE TABLE store_staff (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    store_id UUID NOT NULL,
    user_id UUID NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'STAFF',
    permissions TEXT,
    is_active BOOLEAN NOT NULL DEFAULT FALSE,
    invited_by UUID NOT NULL,
    invited_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    accepted_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_store_staff_store_user UNIQUE (store_id, user_id)
);

CREATE INDEX idx_store_staff_store_id ON store_staff(store_id);
CREATE INDEX idx_store_staff_user_id ON store_staff(user_id);
CREATE INDEX idx_store_staff_role ON store_staff(role);
CREATE INDEX idx_store_staff_is_active ON store_staff(is_active);

-- ==================== STORE FOLLOWERS TABLE ====================
CREATE TABLE store_followers (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    store_id UUID NOT NULL,
    user_id UUID NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_store_followers_store_user UNIQUE (store_id, user_id)
);

CREATE INDEX idx_store_followers_store_id ON store_followers(store_id);
CREATE INDEX idx_store_followers_user_id ON store_followers(user_id);

-- ==================== TRIGGERS FOR UPDATED_AT ====================
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_stores_updated_at
    BEFORE UPDATE ON stores
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_store_staff_updated_at
    BEFORE UPDATE ON store_staff
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- ==================== COMMENTS ====================
COMMENT ON TABLE stores IS 'Store information for marketplace sellers';
COMMENT ON COLUMN stores.status IS 'PENDING, ACTIVE, SUSPENDED, REJECTED, CLOSED';
COMMENT ON COLUMN stores.commission_rate IS 'Platform commission rate (e.g., 0.1000 = 10%)';
COMMENT ON TABLE store_staff IS 'Store staff members with roles and permissions';
COMMENT ON COLUMN store_staff.role IS 'OWNER, MANAGER, STAFF, VIEWER';
COMMENT ON TABLE store_followers IS 'Users following stores for updates';