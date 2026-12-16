-- Messaging Service Demo Data
-- Version 2: Seed demo conversations + messages.
--
-- Conventions (deterministic ids, align with other services):
--   customer1 = 33333333-3333-3333-3333-333333333333
--   customer2 = 44444444-4444-4444-4444-444444444444
--   store1    = aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa (owner seller1)
--   store2    = bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb (owner seller2)
--   store3    = cccccccc-aaaa-bbbb-cccc-333333333333 (owner seller1)
--
-- Conversation ids: cc000000-...-00NN
-- Message ids:      dd000000-...-00NN
--
-- SELLER messages: sender_id carries the STORE id (the store "speaks" through
-- its seller). CUSTOMER messages: sender_id is the customer id.
--
-- The unique partial index uq_conversations_customer_store_order only applies
-- WHERE order_id IS NOT NULL; order-less threads may share (customer, store).

-- ============ CONVERSATION 1: customer1 <-> store1, anchored to delivered order 1 ============
INSERT INTO conversations (id, customer_id, store_id, order_id, subject, created_at, updated_at)
VALUES (
    'cc000000-0000-0000-0000-000000000001',
    '33333333-3333-3333-3333-333333333333',
    'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
    'f0000000-0000-0000-0000-000000000001',
    'Question sur ma commande (fromage de chèvre)',
    CURRENT_TIMESTAMP - INTERVAL '25 days',
    CURRENT_TIMESTAMP - INTERVAL '23 days'
) ON CONFLICT (id) DO NOTHING;

INSERT INTO messages (id, conversation_id, sender_id, sender_type, content, is_read, created_at)
VALUES (
    'dd000000-0000-0000-0000-000000000001',
    'cc000000-0000-0000-0000-000000000001',
    '33333333-3333-3333-3333-333333333333',
    'CUSTOMER',
    'Bonjour, le fromage de chèvre est-il bien affiné à votre goût ? J''aimerais connaître la durée d''affinage.',
    true,
    CURRENT_TIMESTAMP - INTERVAL '25 days'
) ON CONFLICT (id) DO NOTHING;

INSERT INTO messages (id, conversation_id, sender_id, sender_type, content, is_read, created_at)
VALUES (
    'dd000000-0000-0000-0000-000000000002',
    'cc000000-0000-0000-0000-000000000001',
    'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
    'SELLER',
    'Bonjour ! Notre fromage de chèvre est affiné 6 semaines. Il arrive frais, à conserver au réfrigérateur. Bonne dégustation !',
    true,
    CURRENT_TIMESTAMP - INTERVAL '24 days'
) ON CONFLICT (id) DO NOTHING;

INSERT INTO messages (id, conversation_id, sender_id, sender_type, content, is_read, created_at)
VALUES (
    'dd000000-0000-0000-0000-000000000003',
    'cc000000-0000-0000-0000-000000000001',
    '33333333-3333-3333-3333-333333333333',
    'CUSTOMER',
    'Parfait, merci pour la précision ! La livraison a été impeccable.',
    false,
    CURRENT_TIMESTAMP - INTERVAL '23 days'
) ON CONFLICT (id) DO NOTHING;

-- ============ CONVERSATION 2: customer2 <-> store2, order-less (general) ============
INSERT INTO conversations (id, customer_id, store_id, order_id, subject, created_at, updated_at)
VALUES (
    'cc000000-0000-0000-0000-000000000002',
    '44444444-4444-4444-4444-444444444444',
    'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
    NULL,
    'Faiture sur mesure d''un sac à dos',
    CURRENT_TIMESTAMP - INTERVAL '10 days',
    CURRENT_TIMESTAMP - INTERVAL '8 days'
) ON CONFLICT (id) DO NOTHING;

INSERT INTO messages (id, conversation_id, sender_id, sender_type, content, is_read, created_at)
VALUES (
    'dd000000-0000-0000-0000-000000000004',
    'cc000000-0000-0000-0000-000000000002',
    '44444444-4444-4444-4444-444444444444',
    'CUSTOMER',
    'Bonjour, est-il possible de commander un sac à dos en cuir végétal dans une teinte plus claire ?',
    true,
    CURRENT_TIMESTAMP - INTERVAL '10 days'
) ON CONFLICT (id) DO NOTHING;

INSERT INTO messages (id, conversation_id, sender_id, sender_type, content, is_read, created_at)
VALUES (
    'dd000000-0000-0000-0000-000000000005',
    'cc000000-0000-0000-0000-000000000002',
    'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
    'SELLER',
    'Bonjour ! Oui, nous proposons le cuir végétal en teinte sable sur commande, délai de 3 semaines. Souhaitez-vous un devis ?',
    false,
    CURRENT_TIMESTAMP - INTERVAL '8 days'
) ON CONFLICT (id) DO NOTHING;

-- ============ CONVERSATION 3: customer1 <-> store3, anchored to shipped order 4 ============
INSERT INTO conversations (id, customer_id, store_id, order_id, subject, created_at, updated_at)
VALUES (
    'cc000000-0000-0000-0000-000000000003',
    '33333333-3333-3333-3333-333333333333',
    'cccccccc-aaaa-bbbb-cccc-333333333333',
    'f0000000-0000-0000-0000-000000000004',
    'Délai de livraison du pain au levain',
    CURRENT_TIMESTAMP - INTERVAL '1 day',
    CURRENT_TIMESTAMP
) ON CONFLICT (id) DO NOTHING;

INSERT INTO messages (id, conversation_id, sender_id, sender_type, content, is_read, created_at)
VALUES (
    'dd000000-0000-0000-0000-000000000006',
    'cc000000-0000-0000-0000-000000000003',
    '33333333-3333-3333-3333-333333333333',
    'CUSTOMER',
    'Bonjour, ma commande de pain au levain est en cours d''expédition ? Quand est-elle estimée à la livraison ?',
    false,
    CURRENT_TIMESTAMP - INTERVAL '1 day'
) ON CONFLICT (id) DO NOTHING;

INSERT INTO messages (id, conversation_id, sender_id, sender_type, content, is_read, created_at)
VALUES (
    'dd000000-0000-0000-0000-000000000007',
    'cc000000-0000-0000-0000-000000000003',
    'cccccccc-aaaa-bbbb-cccc-333333333333',
    'SELLER',
    'Bonjour ! Le pain est cuit chaque matin et expédié le jour même. Livraison estimée demain midi. Merci pour votre patience.',
    false,
    CURRENT_TIMESTAMP
) ON CONFLICT (id) DO NOTHING;
