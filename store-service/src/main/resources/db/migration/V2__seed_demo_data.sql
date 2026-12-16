-- Store Service Demo Data
-- Version 2: Seed demo stores for sellers
-- Seller 1 (11111111-1111-1111-1111-111111111111) -> Store 1
-- Seller 2 (22222222-2222-2222-2222-222222222222) -> Store 2

-- Store 1: "La Belle Épicerie" owned by seller1
INSERT INTO stores (id, owner_id, name, slug, description, logo_url, banner_url, email, phone, website,
                    address_line1, address_line2, city, state_province, postal_code, country, country_code,
                    status, is_active, commission_rate, created_at, updated_at)
VALUES (
    'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
    '11111111-1111-1111-1111-111111111111',
    'La Belle Épicerie',
    'la-belle-epicerie',
    'Votre épicerie fine française - produits du terroir, vins, fromages et spécialités artisanales.',
    'https://images.unsplash.com/photo-1542838132-92c53300491e?w=200',
    'https://images.unsplash.com/photo-1556909114-f6e7ad7d3136?w=1200',
    'contact@la-belle-epicerie.fr',
    '+33140123456',
    'https://la-belle-epicerie.fr',
    '12 Rue de la Paix',
    'Étage 1',
    'Paris',
    'Île-de-France',
    '75002',
    'France',
    'FR',
    'ACTIVE',
    true,
    0.1000,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT (slug) DO NOTHING;

-- Store 2: "Atelier du Cuir" owned by seller2
INSERT INTO stores (id, owner_id, name, slug, description, logo_url, banner_url, email, phone, website,
                    address_line1, address_line2, city, state_province, postal_code, country, country_code,
                    status, is_active, commission_rate, created_at, updated_at)
VALUES (
    'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
    '22222222-2222-2222-2222-222222222222',
    'Atelier du Cuir',
    'atelier-du-cuir',
    'Marqueterie d''art et articles en cuir faits main - ceintures, sacs, portefeuilles et accessoires.',
    'https://images.unsplash.com/photo-1548036328-c9fa89d128fa?w=200',
    'https://images.unsplash.com/photo-1523293182086-7651a899d37f?w=1200',
    'contact@atelier-du-cuir.fr',
    '+33491234567',
    'https://atelier-du-cuir.fr',
    '45 Cours Mirabeau',
    '',
    'Aix-en-Provence',
    'Provence-Alpes-Côte d''Azur',
    '13100',
    'France',
    'FR',
    'ACTIVE',
    true,
    0.1000,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT (slug) DO NOTHING;

-- Store 3: "Boulangerie & Pâtisserie Provençale" owned by seller1
INSERT INTO stores (id, owner_id, name, slug, description, logo_url, banner_url, email, phone, website,
                    address_line1, address_line2, city, state_province, postal_code, country, country_code,
                    status, is_active, commission_rate, created_at, updated_at)
VALUES (
    'cccccccc-aaaa-bbbb-cccc-333333333333',
    '11111111-1111-1111-1111-111111111111',
    'Boulangerie Provençale',
    'boulangerie-provencale',
    'Pain au levain naturel, viennoiseries au beurre AOP et pâtisseries traditionnelles.',
    'https://images.unsplash.com/photo-1509440159596-0249088772ff?w=200',
    'https://images.unsplash.com/photo-1517433670267-08bbd4be890f?w=1200',
    'contact@boulangerie-provencale.fr',
    '+33491987654',
    'https://boulangerie-provencale.fr',
    '8 Place de l''Horloge',
    '',
    'Avignon',
    'Provence-Alpes-Côte d''Azur',
    '84000',
    'France',
    'FR',
    'ACTIVE',
    true,
    0.1000,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT (slug) DO NOTHING;

-- Store Staff: seller1 is OWNER of store 1
INSERT INTO store_staff (id, store_id, user_id, role, permissions, is_active, invited_by, invited_at, accepted_at, created_at, updated_at)
VALUES (
    'cccccccc-cccc-cccc-cccc-cccccccccccc',
    'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
    '11111111-1111-1111-1111-111111111111',
    'OWNER',
    'ALL',
    true,
    '11111111-1111-1111-1111-111111111111',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT (store_id, user_id) DO NOTHING;

-- Store Staff: seller1 is OWNER of store 3
INSERT INTO store_staff (id, store_id, user_id, role, permissions, is_active, invited_by, invited_at, accepted_at, created_at, updated_at)
VALUES (
    'cccccccc-cccc-cccc-cccc-333333333333',
    'cccccccc-aaaa-bbbb-cccc-333333333333',
    '11111111-1111-1111-1111-111111111111',
    'OWNER',
    'ALL',
    true,
    '11111111-1111-1111-1111-111111111111',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT (store_id, user_id) DO NOTHING;

-- Store Staff: seller2 is OWNER of store 2
INSERT INTO store_staff (id, store_id, user_id, role, permissions, is_active, invited_by, invited_at, accepted_at, created_at, updated_at)
VALUES (
    'dddddddd-dddd-dddd-dddd-dddddddddddd',
    'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
    '22222222-2222-2222-2222-222222222222',
    'OWNER',
    'ALL',
    true,
    '22222222-2222-2222-2222-222222222222',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT (store_id, user_id) DO NOTHING;

-- Store Followers: customer1 follows both stores
INSERT INTO store_followers (id, store_id, user_id, created_at)
VALUES (
    'eeeeeeee-eeee-eeee-eeee-eeeeeeeeeeee',
    'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
    '33333333-3333-3333-3333-333333333333',
    CURRENT_TIMESTAMP
) ON CONFLICT (store_id, user_id) DO NOTHING;

INSERT INTO store_followers (id, store_id, user_id, created_at)
VALUES (
    'ffffffff-ffff-ffff-ffff-ffffffffffff',
    'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
    '33333333-3333-3333-3333-333333333333',
    CURRENT_TIMESTAMP
) ON CONFLICT (store_id, user_id) DO NOTHING;

-- Store Followers: customer2 follows store 1
INSERT INTO store_followers (id, store_id, user_id, created_at)
VALUES (
    '11111111-2222-3333-4444-555555555555',
    'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
    '44444444-4444-4444-4444-444444444444',
    CURRENT_TIMESTAMP
) ON CONFLICT (store_id, user_id) DO NOTHING;

-- Store Followers: customer2 follows store 3
INSERT INTO store_followers (id, store_id, user_id, created_at)
VALUES (
    '22222222-3333-4444-5555-666666666666',
    'cccccccc-aaaa-bbbb-cccc-333333333333',
    '44444444-4444-4444-4444-444444444444',
    CURRENT_TIMESTAMP
) ON CONFLICT (store_id, user_id) DO NOTHING;