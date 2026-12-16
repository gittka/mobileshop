-- Order Service Demo Data
-- Version 2: Seed demo orders + order items + cart items.
--
-- Conventions (deterministic ids, align with other services):
--   customer1 = 33333333-3333-3333-3333-333333333333
--   customer2 = 44444444-4444-4444-4444-444444444444
--   store1    = aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa (owner seller1)
--   store2    = bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb (owner seller2)
--   store3    = cccccccc-aaaa-bbbb-cccc-333333333333 (owner seller1)
--
-- Order ids:   f0000000-...-00NN
-- Item ids:    ee000000-...-00NN
-- Cart ids:    ff000000-...-00NN
--
-- Catalog product / variant ids (from catalog-service seeds):
--   P1 b000...0001 (store1)  default variant d000...0001 @ 14.90  EPIC-CHEVRE-001
--   P2 b000...0002 (store1)  default variant d000...0002 @ 24.50  EPIC-VINR-002
--   P3 b000...0003 (store1)  default variant d000...0003 @ 32.00  EPIC-CHARC-003
--   P4 b000...0004 (store2)  variants d000...0004 S@74.90 / 0005 M@79.90 / 0006 L@84.90
--   P5 b000...0005 (store2)  default variant d000...0007 @ 149.00 CUIS-SAC-002
--   P20 b000...0020 (store3) default variant d000...0022 @ 3.90  BOUL-BOULE-001
--
-- DELIVERED orders are used by the review service to satisfy proof-of-purchase.

-- ============ ORDER 1: customer1 -> store1, DELIVERED ============
INSERT INTO orders (id, customer_id, store_id, status, total_amount, currency,
                    shipping_address_id, billing_address_id, created_at, updated_at)
VALUES (
    'f0000000-0000-0000-0000-000000000001',
    '33333333-3333-3333-3333-333333333333',
    'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
    'DELIVERED', 61.8000, 'EUR',
    NULL, NULL,
    CURRENT_TIMESTAMP - INTERVAL '30 days',
    CURRENT_TIMESTAMP - INTERVAL '24 days'
) ON CONFLICT (id) DO NOTHING;

INSERT INTO order_items (id, order_id, product_id, variant_id, quantity, price_at_purchase, product_name, sku)
VALUES (
    'ee000000-0000-0000-0000-000000000001',
    'f0000000-0000-0000-0000-000000000001',
    'b0000000-0000-0000-0000-000000000001',
    'd0000000-0000-0000-0000-000000000001',
    2, 14.9000, 'Fromage de chèvre affiné', 'EPIC-CHEVRE-001')
ON CONFLICT (id) DO NOTHING;

INSERT INTO order_items (id, order_id, product_id, variant_id, quantity, price_at_purchase, product_name, sku)
VALUES (
    'ee000000-0000-0000-0000-000000000002',
    'f0000000-0000-0000-0000-000000000001',
    'b0000000-0000-0000-0000-000000000003',
    'd0000000-0000-0000-0000-000000000003',
    1, 32.0000, 'Charcuterie du terroir', 'EPIC-CHARC-003')
ON CONFLICT (id) DO NOTHING;

-- ============ ORDER 2: customer2 -> store2, DELIVERED ============
INSERT INTO orders (id, customer_id, store_id, status, total_amount, currency,
                    shipping_address_id, billing_address_id, created_at, updated_at)
VALUES (
    'f0000000-0000-0000-0000-000000000002',
    '44444444-4444-4444-4444-444444444444',
    'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
    'DELIVERED', 228.9000, 'EUR',
    NULL, NULL,
    CURRENT_TIMESTAMP - INTERVAL '20 days',
    CURRENT_TIMESTAMP - INTERVAL '15 days'
) ON CONFLICT (id) DO NOTHING;

INSERT INTO order_items (id, order_id, product_id, variant_id, quantity, price_at_purchase, product_name, sku)
VALUES (
    'ee000000-0000-0000-0000-000000000003',
    'f0000000-0000-0000-0000-000000000002',
    'b0000000-0000-0000-0000-000000000004',
    'd0000000-0000-0000-0000-000000000005',
    1, 79.9000, 'Ceinture en cuir pleine fleur', 'CUIS-CEINT-001-M')
ON CONFLICT (id) DO NOTHING;

INSERT INTO order_items (id, order_id, product_id, variant_id, quantity, price_at_purchase, product_name, sku)
VALUES (
    'ee000000-0000-0000-0000-000000000004',
    'f0000000-0000-0000-0000-000000000002',
    'b0000000-0000-0000-0000-000000000005',
    'd0000000-0000-0000-0000-000000000007',
    1, 149.0000, 'Sac en cuir cousu main', 'CUIS-SAC-002')
ON CONFLICT (id) DO NOTHING;

-- ============ ORDER 3: customer1 -> store1, PAID ============
INSERT INTO orders (id, customer_id, store_id, status, total_amount, currency,
                    shipping_address_id, billing_address_id, created_at, updated_at)
VALUES (
    'f0000000-0000-0000-0000-000000000003',
    '33333333-3333-3333-3333-333333333333',
    'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
    'PAID', 24.5000, 'EUR',
    NULL, NULL,
    CURRENT_TIMESTAMP - INTERVAL '3 days',
    CURRENT_TIMESTAMP - INTERVAL '2 days'
) ON CONFLICT (id) DO NOTHING;

INSERT INTO order_items (id, order_id, product_id, variant_id, quantity, price_at_purchase, product_name, sku)
VALUES (
    'ee000000-0000-0000-0000-000000000005',
    'f0000000-0000-0000-0000-000000000003',
    'b0000000-0000-0000-0000-000000000002',
    'd0000000-0000-0000-0000-000000000002',
    1, 24.5000, 'Vin rouge du terroir', 'EPIC-VINR-002')
ON CONFLICT (id) DO NOTHING;

-- ============ ORDER 4: customer1 -> store3, SHIPPED ============
INSERT INTO orders (id, customer_id, store_id, status, total_amount, currency,
                    shipping_address_id, billing_address_id, created_at, updated_at)
VALUES (
    'f0000000-0000-0000-0000-000000000004',
    '33333333-3333-3333-3333-333333333333',
    'cccccccc-aaaa-bbbb-cccc-333333333333',
    'SHIPPED', 3.9000, 'EUR',
    NULL, NULL,
    CURRENT_TIMESTAMP - INTERVAL '1 day',
    CURRENT_TIMESTAMP
) ON CONFLICT (id) DO NOTHING;

INSERT INTO order_items (id, order_id, product_id, variant_id, quantity, price_at_purchase, product_name, sku)
VALUES (
    'ee000000-0000-0000-0000-000000000006',
    'f0000000-0000-0000-0000-000000000004',
    'b0000000-0000-0000-0000-000000000020',
    'd0000000-0000-0000-0000-000000000022',
    1, 3.9000, 'Boule de pain au levain', 'BOUL-BOULE-001')
ON CONFLICT (id) DO NOTHING;

-- ============ ORDER 5: customer2 -> store2, PENDING ============
INSERT INTO orders (id, customer_id, store_id, status, total_amount, currency,
                    shipping_address_id, billing_address_id, created_at, updated_at)
VALUES (
    'f0000000-0000-0000-0000-000000000005',
    '44444444-4444-4444-4444-444444444444',
    'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
    'PENDING', 74.9000, 'EUR',
    NULL, NULL,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT (id) DO NOTHING;

INSERT INTO order_items (id, order_id, product_id, variant_id, quantity, price_at_purchase, product_name, sku)
VALUES (
    'ee000000-0000-0000-0000-000000000007',
    'f0000000-0000-0000-0000-000000000005',
    'b0000000-0000-0000-0000-000000000004',
    'd0000000-0000-0000-0000-000000000004',
    1, 74.9000, 'Ceinture en cuir pleine fleur', 'CUIS-CEINT-001-S')
ON CONFLICT (id) DO NOTHING;

-- ============ ORDER 6: customer1 -> store1, CANCELLED ============
INSERT INTO orders (id, customer_id, store_id, status, total_amount, currency,
                    shipping_address_id, billing_address_id, created_at, updated_at)
VALUES (
    'f0000000-0000-0000-0000-000000000006',
    '33333333-3333-3333-3333-333333333333',
    'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
    'CANCELLED', 32.0000, 'EUR',
    NULL, NULL,
    CURRENT_TIMESTAMP - INTERVAL '6 days',
    CURRENT_TIMESTAMP - INTERVAL '5 days'
) ON CONFLICT (id) DO NOTHING;

INSERT INTO order_items (id, order_id, product_id, variant_id, quantity, price_at_purchase, product_name, sku)
VALUES (
    'ee000000-0000-0000-0000-000000000008',
    'f0000000-0000-0000-0000-000000000006',
    'b0000000-0000-0000-0000-000000000003',
    'd0000000-0000-0000-0000-000000000003',
    1, 32.0000, 'Charcuterie du terroir', 'EPIC-CHARC-003')
ON CONFLICT (id) DO NOTHING;

-- ============ CART ITEMS ============
-- customer1 has wine + cheese sitting in the cart for store1
INSERT INTO cart_items (id, customer_id, product_id, variant_id, quantity)
VALUES (
    'ff000000-0000-0000-0000-000000000001',
    '33333333-3333-3333-3333-333333333333',
    'b0000000-0000-0000-0000-000000000002',
    'd0000000-0000-0000-0000-000000000002',
    2)
ON CONFLICT (customer_id, product_id, variant_id) DO NOTHING;

INSERT INTO cart_items (id, customer_id, product_id, variant_id, quantity)
VALUES (
    'ff000000-0000-0000-0000-000000000002',
    '44444444-4444-4444-4444-444444444444',
    'b0000000-0000-0000-0000-000000000005',
    'd0000000-0000-0000-0000-000000000007',
    1)
ON CONFLICT (customer_id, product_id, variant_id) DO NOTHING;
