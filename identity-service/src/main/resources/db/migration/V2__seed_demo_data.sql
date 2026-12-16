-- Identity Service Demo Data
-- Version 2: Seed demo users (2 sellers, 2 customers)
-- Passwords: Seller@123, Customer@123 (BCrypt cost 12)

-- Seller 1
INSERT INTO users (id, email, password_hash, first_name, last_name, phone, is_active, email_verified, created_at, updated_at)
VALUES (
    '11111111-1111-1111-1111-111111111111',
    'seller1@marketplace.local',
    '$2a$12$qQZ1xlA/7hysBLg3BblOVuRPMGhS5rm8m6CmtWY.u4HBPMpVF/0pm',
    'Marie',
    'Dubois',
    '+33123456789',
    true,
    true,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT (email) DO NOTHING;

INSERT INTO user_roles (user_id, role)
VALUES ('11111111-1111-1111-1111-111111111111', 'SELLER')
ON CONFLICT DO NOTHING;

INSERT INTO user_roles (user_id, role)
VALUES ('11111111-1111-1111-1111-111111111111', 'CUSTOMER')
ON CONFLICT DO NOTHING;

-- Seller 2
INSERT INTO users (id, email, password_hash, first_name, last_name, phone, is_active, email_verified, created_at, updated_at)
VALUES (
    '22222222-2222-2222-2222-222222222222',
    'seller2@marketplace.local',
    '$2a$12$qQZ1xlA/7hysBLg3BblOVuRPMGhS5rm8m6CmtWY.u4HBPMpVF/0pm',
    'Jean',
    'Martin',
    '+33123456790',
    true,
    true,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT (email) DO NOTHING;

INSERT INTO user_roles (user_id, role)
VALUES ('22222222-2222-2222-2222-222222222222', 'SELLER')
ON CONFLICT DO NOTHING;

INSERT INTO user_roles (user_id, role)
VALUES ('22222222-2222-2222-2222-222222222222', 'CUSTOMER')
ON CONFLICT DO NOTHING;

-- Customer 1
INSERT INTO users (id, email, password_hash, first_name, last_name, phone, is_active, email_verified, created_at, updated_at)
VALUES (
    '33333333-3333-3333-3333-333333333333',
    'customer1@marketplace.local',
    '$2a$12$mJbDuPYILdRnBVUQL7F5MOwVTOe87b1xc19aMGPfZ0CkkjAmeYu56',
    'Sophie',
    'Lefevre',
    '+33123456791',
    true,
    true,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT (email) DO NOTHING;

INSERT INTO user_roles (user_id, role)
VALUES ('33333333-3333-3333-3333-333333333333', 'CUSTOMER')
ON CONFLICT DO NOTHING;

-- Customer 2
INSERT INTO users (id, email, password_hash, first_name, last_name, phone, is_active, email_verified, created_at, updated_at)
VALUES (
    '44444444-4444-4444-4444-444444444444',
    'customer2@marketplace.local',
    '$2a$12$mJbDuPYILdRnBVUQL7F5MOwVTOe87b1xc19aMGPfZ0CkkjAmeYu56',
    'Pierre',
    'Moreau',
    '+33123456792',
    true,
    true,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT (email) DO NOTHING;

INSERT INTO user_roles (user_id, role)
VALUES ('44444444-4444-4444-4444-444444444444', 'CUSTOMER')
ON CONFLICT DO NOTHING;