-- Review Service Demo Data
-- Version 2: Seed demo reviews.
--
-- Conventions (deterministic ids, align with other services):
--   customer1 = 33333333-3333-3333-3333-333333333333
--   customer2 = 44444444-4444-4444-4444-444444444444
--   store1    = aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa
--   store2    = bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb
--
-- Review ids: 01000000-...-00NN
--
-- Each review is anchored to a DELIVERED order that contains the reviewed
-- product, so it passes the review-service proof-of-purchase check. The
-- unique index uq_reviews_customer_product is respected (one review per
-- (customer, product)).

-- ============ REVIEW 1: customer1 -> cheese (P1), via delivered order 1 ============
INSERT INTO reviews (id, customer_id, product_id, store_id, order_id, rating, title, content,
                     visible, flag_count, created_at, updated_at)
VALUES (
    '01000000-0000-0000-0000-000000000001',
    '33333333-3333-3333-3333-333333333333',
    'b0000000-0000-0000-0000-000000000001',
    'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
    'f0000000-0000-0000-0000-000000000001',
    5,
    'Chèvre exceptionnel',
    'Fromage bien affiné, texture fondante, un vrai plaisir. La livraison a été soignée.',
    true, 0,
    CURRENT_TIMESTAMP - INTERVAL '20 days',
    CURRENT_TIMESTAMP - INTERVAL '20 days'
) ON CONFLICT (customer_id, product_id) DO NOTHING;

-- ============ REVIEW 2: customer2 -> bag (P5), via delivered order 2 ============
INSERT INTO reviews (id, customer_id, product_id, store_id, order_id, rating, title, content,
                     visible, flag_count, created_at, updated_at)
VALUES (
    '01000000-0000-0000-0000-000000000002',
    '44444444-4444-4444-4444-444444444444',
    'b0000000-0000-0000-0000-000000000005',
    'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
    'f0000000-0000-0000-0000-000000000002',
    4,
    'Cuir de qualité',
    'Sac très bien cousu, cuir souple. La teinte est un peu plus foncée que sur les photos, mais globalement satisfait.',
    true, 0,
    CURRENT_TIMESTAMP - INTERVAL '12 days',
    CURRENT_TIMESTAMP - INTERVAL '12 days'
) ON CONFLICT (customer_id, product_id) DO NOTHING;

-- ============ REVIEW 3: customer2 -> belt (P4, M), via delivered order 2 ============
INSERT INTO reviews (id, customer_id, product_id, store_id, order_id, rating, title, content,
                     visible, flag_count, created_at, updated_at)
VALUES (
    '01000000-0000-0000-0000-000000000003',
    '44444444-4444-4444-4444-444444444444',
    'b0000000-0000-0000-0000-000000000004',
    'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
    'f0000000-0000-0000-0000-000000000002',
    4,
    'Boucle solide',
    'Très bon maintien, taille M parfaite. Coutures sellier soignées. Je recommande.',
    true, 0,
    CURRENT_TIMESTAMP - INTERVAL '12 days',
    CURRENT_TIMESTAMP - INTERVAL '12 days'
) ON CONFLICT (customer_id, product_id) DO NOTHING;

-- ============ REVIEW 4: customer1 -> honey (P11) — flagged by seller, hidden ============
INSERT INTO reviews (id, customer_id, product_id, store_id, order_id, rating, title, content,
                     visible, flag_count, created_at, updated_at)
VALUES (
    '01000000-0000-0000-0000-000000000004',
    '33333333-3333-3333-3333-333333333333',
    'b0000000-0000-0000-0000-000000000011',
    'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
    NULL,
    1,
    'Miel trop liquide',
    'Rendu différent de ce que j''attendais. Le vendeur a masqué cet avis car il mentionnait un concurrent.',
    false, 1,
    CURRENT_TIMESTAMP - INTERVAL '5 days',
    CURRENT_TIMESTAMP - INTERVAL '4 days'
) ON CONFLICT (customer_id, product_id) DO NOTHING;
