-- Notification Service Demo Data
-- Version 2: Seed demo notifications.
--
-- Conventions (deterministic, align with other services):
--   seller1   = 11111111-1111-1111-1111-111111111111  (owner of store1 & store3)
--   seller2   = 22222222-2222-2222-2222-222222222222  (owner of store2)
--   customer1 = 33333333-3333-3333-3333-333333333333
--   customer2 = 44444444-4444-4444-4444-444444444444
--
-- Each notification carries a distinct (event_id, recipient_id, type) triple so
-- the service-level dedup check (existsByEventIdAndRecipientIdAndType) is
-- never falsely hit. id is BIGINT IDENTITY (BY DEFAULT) — supplied explicitly.
-- Payment notifications are worded as demo (simulated) transactions.

-- ============ SELLER-side: new order created (seller1 / store1) ============
INSERT INTO notifications (id, recipient_id, type, title, body, link, related_order_id, related_store_id,
                           attributes, is_read, read_at, email_sent, event_id)
VALUES (
    1,
    '11111111-1111-1111-1111-111111111111',
    'ORDER_CREATED',
    'Nouvelle commande reçue',
    'La Belle Épicerie a reçu une nouvelle commande (2 articles, total 61.80 EUR).',
    '/seller/orders/f0000000-0000-0000-0000-000000000001',
    'f0000000-0000-0000-0000-000000000001',
    'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
    '{"storeName":"La Belle Épicerie","currency":"EUR","total":61.80,"itemsCount":2}',
    true, CURRENT_TIMESTAMP - INTERVAL '30 days', true,
    'order-created-f000-0001'
) ON CONFLICT DO NOTHING;

-- ============ SELLER-side: payment completed (seller2 / store2, simulated) ============
INSERT INTO notifications (id, recipient_id, type, title, body, link, related_order_id, related_store_id,
                           attributes, is_read, read_at, email_sent, event_id)
VALUES (
    2,
    '22222222-2222-2222-2222-222222222222',
    'PAYMENT_RECEIVED',
    'Simulated payment received (228.90 EUR)',
    'A simulated (demo) payment of 228.90 EUR was recorded for order f000...0002. This is a demo transaction, not a real bank charge.',
    '/seller/orders/f0000000-0000-0000-0000-000000000002',
    'f0000000-0000-0000-0000-000000000002',
    'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
    '{"storeName":"Atelier du Cuir","currency":"EUR","total":228.90,"simulated":true}',
    true, CURRENT_TIMESTAMP - INTERVAL '20 days', true,
    'payment-completed-f000-0002'
) ON CONFLICT DO NOTHING;

-- ============ SELLER-side: new review received (seller2 / store2) ============
INSERT INTO notifications (id, recipient_id, type, title, body, link, related_order_id, related_store_id,
                           attributes, is_read, read_at, email_sent, event_id)
VALUES (
    3,
    '22222222-2222-2222-2222-222222222222',
    'REVIEW_RECEIVED',
    'Nouvel avis reçu (4/5)',
    'Un client a laissé un avis 4/5 sur « Sac en cuir cousu main ». Consultez et modérez si besoin.',
    '/seller/reviews/01000000-0000-0000-0000-000000000002',
    'f0000000-0000-0000-0000-000000000002',
    'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
    '{"rating":4,"productName":"Sac en cuir cousu main","flagCount":0}',
    false, NULL, false,
    'review-created-p000-0002'
) ON CONFLICT DO NOTHING;

-- ============ CUSTOMER-side: order status changed (customer1) ============
INSERT INTO notifications (id, recipient_id, type, title, body, link, related_order_id, related_store_id,
                           attributes, is_read, read_at, email_sent, event_id)
VALUES (
    4,
    '33333333-3333-3333-3333-333333333333',
    'ORDER_STATUS_CHANGED',
    'Votre commande est en route',
    'Votre commande f000...0004 (Boulangerie Provençale) a été expédiée. Livraison estimée demain midi.',
    '/customer/orders/f0000000-0000-0000-0000-000000000004',
    'f0000000-0000-0000-0000-000000000004',
    'cccccccc-aaaa-bbbb-cccc-333333333333',
    '{"fromStatus":"PAID","toStatus":"SHIPPED"}',
    false, NULL, true,
    'order-status-f000-0004-shipped'
) ON CONFLICT DO NOTHING;

-- ============ CUSTOMER-side: message received (customer1) ============
INSERT INTO notifications (id, recipient_id, type, title, body, link, related_order_id, related_store_id,
                           attributes, is_read, read_at, email_sent, event_id)
VALUES (
    5,
    '33333333-3333-3333-3333-333333333333',
    'MESSAGE_RECEIVED',
    'Nouveau message de La Belle Épicerie',
    '« Bonjour ! Notre fromage de chèvre est affiné 6 semaines… » Ouvrir la conversation.',
    '/messaging/cc000000-0000-0000-0000-000000000001',
    'f0000000-0000-0000-0000-000000000001',
    'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
    '{"conversationId":"cc000000-0000-0000-0000-000000000001"}',
    true, CURRENT_TIMESTAMP - INTERVAL '24 days', false,
    'message-sent-m000-0001'
) ON CONFLICT DO NOTHING;

-- ============ CUSTOMER-side: payment failed (customer2, simulated) ============
INSERT INTO notifications (id, recipient_id, type, title, body, link, related_order_id, related_store_id,
                           attributes, is_read, read_at, email_sent, event_id)
VALUES (
    6,
    '44444444-4444-4444-4444-444444444444',
    'PAYMENT_FAILED',
    'Échec du paiement (démonstration)',
    'Le paiement simulé de 74.90 EUR pour la commande f000...0005 n''a pas abouti. Il s''agit d''une transaction de démonstration, aucun débit réel n''a eu lieu.',
    '/customer/orders/f0000000-0000-0000-0000-000000000005',
    'f0000000-0000-0000-0000-000000000005',
    'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
    '{"currency":"EUR","total":74.90,"simulated":true,"reason":"DEMO_DECLINED"}',
    false, NULL, true,
    'payment-failed-f000-0005'
) ON CONFLICT DO NOTHING;
