-- Catalog Service Demo Data
-- Version 2: Seed demo categories, brands, products and variants.
--
-- Cross-service reference UUIDs (kept deterministic so every service's seed
-- lines up):
--   stores:  aaaaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa (La Belle Épicerie, seller1)
--            bbbbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb (Atelier du Cuir, seller2)
--   users:   11111111-1111-1111-1111-111111111111 (seller1)
--            22222222-2222-2222-2222-222222222222 (seller2)

-- ==================== CATEGORIES ====================
INSERT INTO categories (id, name, slug, description, parent_id, is_active, sort_order, created_at, updated_at, created_by)
VALUES ('a0000000-0000-0000-0000-000000000001', 'Alimentation', 'alimentation',
        'Produits frais, épiceries fines et spécialités du terroir.', NULL, true, 1,
        CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, '00000000-0000-0000-0000-000000000001')
ON CONFLICT (slug) DO NOTHING;

INSERT INTO categories (id, name, slug, description, parent_id, is_active, sort_order, created_at, updated_at, created_by)
VALUES ('a0000000-0000-0000-0000-000000000002', 'Fromages', 'fromages',
        'Fromages frais et affinés, fromages à pâte molle et chèvrerie.',
        'a0000000-0000-0000-0000-000000000001', true, 1,
        CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, '00000000-0000-0000-0000-000000000001')
ON CONFLICT (slug) DO NOTHING;

INSERT INTO categories (id, name, slug, description, parent_id, is_active, sort_order, created_at, updated_at, created_by)
VALUES ('a0000000-0000-0000-0000-000000000003', 'Vins & Spiritueux', 'vins-es-spiritueux',
        'Vins régionaux, champagnes et spiritueux distillés en France.',
        'a0000000-0000-0000-0000-000000000001', true, 2,
        CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, '00000000-0000-0000-0000-000000000001')
ON CONFLICT (slug) DO NOTHING;

INSERT INTO categories (id, name, slug, description, parent_id, is_active, sort_order, created_at, updated_at, created_by)
VALUES ('a0000000-0000-0000-0000-000000000004', 'Mode & Accessoires', 'mode-es-accessoires',
        'Vêtements, maroquinerie et accessoires de qualité artisanale.', NULL, true, 2,
        CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, '00000000-0000-0000-0000-000000000001')
ON CONFLICT (slug) DO NOTHING;

INSERT INTO categories (id, name, slug, description, parent_id, is_active, sort_order, created_at, updated_at, created_by)
VALUES ('a0000000-0000-0000-0000-000000000005', 'Cuir & Maroquinerie', 'cuir-es-maroquinerie',
        'Articles en cuir fait main : ceintures, sacs, portefeuilles.',
        'a0000000-0000-0000-0000-000000000004', true, 1,
        CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, '00000000-0000-0000-0000-000000000001')
ON CONFLICT (slug) DO NOTHING;

INSERT INTO categories (id, name, slug, description, parent_id, is_active, sort_order, created_at, updated_at, created_by)
VALUES ('a0000000-0000-0000-0000-000000000006', 'Pain & Viennoiseries', 'pain-es-viennoiseries',
        'Pains au levain naturel et viennoiseries au beurre AOP.',
        'a0000000-0000-0000-0000-000000000001', true, 3,
        CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, '00000000-0000-0000-0000-000000000001')
ON CONFLICT (slug) DO NOTHING;

INSERT INTO categories (id, name, slug, description, parent_id, is_active, sort_order, created_at, updated_at, created_by)
VALUES ('a0000000-0000-0000-0000-000000000007', 'Épicerie Douce', 'epicerie-douce',
        'Chocolats, confiseries, miels et confitures artisanales.',
        'a0000000-0000-0000-0000-000000000001', true, 4,
        CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, '00000000-0000-0000-0000-000000000001')
ON CONFLICT (slug) DO NOTHING;

INSERT INTO categories (id, name, slug, description, parent_id, is_active, sort_order, created_at, updated_at, created_by)
VALUES ('a0000000-0000-0000-0000-000000000008', 'Maison & Art de la Table', 'maison-es-art-de-la-table',
        'Textiles de maison, vaisselle et art de recevoir.', NULL, true, 3,
        CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, '00000000-0000-0000-0000-000000000001')
ON CONFLICT (slug) DO NOTHING;

-- ==================== BRANDS ====================
INSERT INTO brands (id, name, slug, description, is_active, sort_order, created_at, updated_at, created_by)
VALUES ('c0000000-0000-0000-0000-000000000001', 'Domaine des Coteaux', 'domaine-des-coteaux',
        'Vigneron indépendant, vins en cuvaison naturelle.', true, 1,
        CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, '00000000-0000-0000-0000-000000000001')
ON CONFLICT (slug) DO NOTHING;

INSERT INTO brands (id, name, slug, description, is_active, sort_order, created_at, updated_at, created_by)
VALUES ('c0000000-0000-0000-0000-000000000002', 'Maison Léger', 'maison-leger',
        'Maroquinerie française depuis 1932, cuir pleine fleur tanné végétal.', true, 2,
        CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, '00000000-0000-0000-0000-000000000001')
ON CONFLICT (slug) DO NOTHING;

-- ==================== PRODUCTS — Store 1: La Belle Épicerie ====================
-- Product P1: Fromage de chèvre
INSERT INTO products (id, store_id, category_id, brand_id, name, slug, description, short_description, sku,
                      status, visibility, base_price, compare_at_price, cost_price, currency, tax_class,
                      track_inventory, published_at, created_at, updated_at, created_by)
VALUES (
    'b0000000-0000-0000-0000-000000000001',
    'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
    'a0000000-0000-0000-0000-000000000002',
    NULL,
    'Fromage de chèvre affiné',
    'fromage-de-chevre-affine',
    'Chèvre affiné 5 semaines, pâte molle à croûte lavée. Produit en Normandie, affinage en cave.',
    'Fromage de chèvre affiné, cave affinée 5 semaines.',
    'EPIC-CHEVRE-001',
    'ACTIVE', 'VISIBLE', 14.9000, 18.0000, 9.5000, 'EUR', 'STANDARD',
    true, CURRENT_TIMESTAMP - INTERVAL '30 days', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

-- Product P2: Rouge du domaine
INSERT INTO products (id, store_id, category_id, brand_id, name, slug, description, short_description, sku,
                      status, visibility, base_price, compare_at_price, cost_price, currency, tax_class,
                      track_inventory, published_at, created_at, updated_at, created_by)
VALUES (
    'b0000000-0000-0000-0000-000000000002',
    'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
    'a0000000-0000-0000-0000-000000000003',
    'c0000000-0000-0000-0000-000000000001',
    'Rouge du Domaine, 75 cl',
    'rouge-du-domaine-75-cl',
    'Assemblage Pinot Noir / Syrah. Élevage en foudre, sans filtration.',
    'Rouge du Domaine 75 cl, élevage en foudre.',
    'EPIC-VINR-002',
    'ACTIVE', 'VISIBLE', 24.5000, NULL, 14.0000, 'EUR', 'STANDARD',
    true, CURRENT_TIMESTAMP - INTERVAL '30 days', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

-- Product P3: Coffret de charcuterie
INSERT INTO products (id, store_id, category_id, brand_id, name, slug, description, short_description, sku,
                      status, visibility, base_price, compare_at_price, cost_price, currency, tax_class,
                      track_inventory, published_at, created_at, updated_at, created_by)
VALUES (
    'b0000000-0000-0000-0000-000000000003',
    'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
    'a0000000-0000-0000-0000-000000000001',
    NULL,
    'Coffret de charcuterie artisanale',
    'coffret-de-charcuterie-artisanale',
    'Jambon affiné, saucisson sec et rillettes au poivre de Seignosse. Coffret 600 g.',
    'Coffret 600 g de charcuterie artisanale française.',
    'EPIC-CHARC-003',
    'ACTIVE', 'VISIBLE', 32.0000, 38.0000, 21.0000, 'EUR', 'STANDARD',
    true, CURRENT_TIMESTAMP - INTERVAL '14 days', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

-- ==================== PRODUCTS — Store 2: Atelier du Cuir ====================
-- Product P4: Ceinture en cuir (with size variants)
INSERT INTO products (id, store_id, category_id, brand_id, name, slug, description, short_description, sku,
                      status, visibility, base_price, compare_at_price, cost_price, currency, tax_class,
                      track_inventory, published_at, created_at, updated_at, created_by)
VALUES (
    'b0000000-0000-0000-0000-000000000004',
    'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
    'a0000000-0000-0000-0000-000000000005',
    'c0000000-0000-0000-0000-000000000002',
    'Ceinture en cuir pleine fleur',
    'ceinture-en-cuir-pleine-fleur',
    'Cuir de vachette tanné végétal, boucle en laiton brossé. Fabriquée à la main à Aix-en-Provence.',
    'Ceinture cuir pleine fleur, boucle laiton.',
    'CUIS-CEINT-001',
    'ACTIVE', 'VISIBLE', 79.9000, NULL, 42.0000, 'EUR', 'STANDARD',
    true, CURRENT_TIMESTAMP - INTERVAL '21 days', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '22222222-2222-2222-2222-222222222222')
ON CONFLICT (sku) DO NOTHING;

-- Product P5: Sac à main
INSERT INTO products (id, store_id, category_id, brand_id, name, slug, description, short_description, sku,
                      status, visibility, base_price, compare_at_price, cost_price, currency, tax_class,
                      track_inventory, published_at, created_at, updated_at, created_by)
VALUES (
    'b0000000-0000-0000-0000-000000000005',
    'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
    'a0000000-0000-0000-0000-000000000005',
    'c0000000-0000-0000-0000-000000000002',
    'Sac à main Le Grand Voyage',
    'sac-a-main-le-grand-voyage',
    'Sac structuré en cuir pleine fleur, doublure en toile de coton, poche intérieure zippée.',
    'Sac structuré, doublure coton, poche zippée.',
    'CUIS-SAC-002',
    'ACTIVE', 'VISIBLE', 149.0000, 175.0000, 89.0000, 'EUR', 'STANDARD',
    true, CURRENT_TIMESTAMP - INTERVAL '21 days', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '22222222-2222-2222-2222-222222222222')
ON CONFLICT (sku) DO NOTHING;

-- ==================== PRODUCTS P6–P30 (expanded demo catalog) ====================
-- Store 1: La Belle Épicerie (owner seller1) — Alimentation & Épiceries
INSERT INTO products (id, store_id, category_id, brand_id, name, slug, description, short_description, sku,
                      status, visibility, base_price, compare_at_price, cost_price, currency, tax_class,
                      track_inventory, published_at, created_at, updated_at, created_by)
VALUES (
    'b0000000-0000-0000-0000-000000000006',
    'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
    'a0000000-0000-0000-0000-000000000001',
    NULL,
    'Huile d''olive vierge extra',
    'huile-d-olive-vierge-extra',
    'Première pression à froid, notes vertes et amandes. Bouteille 75 cl en verre ambré.',
    'Huile d''olive VEO 75 cl, première pression à froid.',
    'EPIC-HUILE-004',
    'ACTIVE', 'VISIBLE', 12.5000, NULL, 7.2000, 'EUR', 'STANDARD',
    true, CURRENT_TIMESTAMP - INTERVAL '28 days', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO products (id, store_id, category_id, brand_id, name, slug, description, short_description, sku,
                      status, visibility, base_price, compare_at_price, cost_price, currency, tax_class,
                      track_inventory, published_at, created_at, updated_at, created_by)
VALUES (
    'b0000000-0000-0000-0000-000000000007',
    'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
    'a0000000-0000-0000-0000-000000000006',
    NULL,
    'Pain de campagne au levain',
    'pain-de-campagne-au-levain',
    'Farine T80 de meule, fermentation lente de 36 h. Cuisson au four à sole de pierre.',
    'Pain de campagne au levain, fermentation lente.',
    'EPIC-PAIN-005',
    'ACTIVE', 'VISIBLE', 4.8000, NULL, 2.1000, 'EUR', 'STANDARD',
    true, CURRENT_TIMESTAMP - INTERVAL '7 days', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO products (id, store_id, category_id, brand_id, name, slug, description, short_description, sku,
                      status, visibility, base_price, compare_at_price, cost_price, currency, tax_class,
                      track_inventory, published_at, created_at, updated_at, created_by)
VALUES (
    'b0000000-0000-0000-0000-000000000008',
    'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
    'a0000000-0000-0000-0000-000000000006',
    NULL,
    'Coffret de croissants au beurre AOP',
    'coffret-de-croissants-au-beurre-aop',
    'Six croissants pétri au beurre AOP Charentes-Poitou, dorés à la main.',
    '6 croissants au beurre AOP, dorés à la main.',
    'EPIC-CROIS-006',
    'ACTIVE', 'VISIBLE', 9.6000, 11.0000, 4.5000, 'EUR', 'STANDARD',
    true, CURRENT_TIMESTAMP - INTERVAL '7 days', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO products (id, store_id, category_id, brand_id, name, slug, description, short_description, sku,
                      status, visibility, base_price, compare_at_price, cost_price, currency, tax_class,
                      track_inventory, published_at, created_at, updated_at, created_by)
VALUES (
    'b0000000-0000-0000-0000-000000000009',
    'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
    'a0000000-0000-0000-0000-000000000003',
    'c0000000-0000-0000-0000-000000000001',
    'Blanc du Domaine, 75 cl',
    'blanc-du-domaine-75-cl',
    'Chardonnay et Sauvignon de la vallée, élevage sur lies fines. Service frais 8-10°C.',
    'Blanc du Domaine 75 cl, service frais.',
    'EPIC-VINB-007',
    'ACTIVE', 'VISIBLE', 19.9000, NULL, 11.5000, 'EUR', 'STANDARD',
    true, CURRENT_TIMESTAMP - INTERVAL '28 days', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO products (id, store_id, category_id, brand_id, name, slug, description, short_description, sku,
                      status, visibility, base_price, compare_at_price, cost_price, currency, tax_class,
                      track_inventory, published_at, created_at, updated_at, created_by)
VALUES (
    'b0000000-0000-0000-0000-000000000010',
    'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
    'a0000000-0000-0000-0000-000000000003',
    'c0000000-0000-0000-0000-000000000001',
    'Coffret 6 vins du terroir',
    'coffret-6-vins-du-terroir',
    'Sélection de six vins régionaux (rouge, blanc, rosé) choisis par le vigneron. Coffret bois.',
    'Coffret 6 vins régionaux, coffret bois.',
    'EPIC-COFFR-008',
    'ACTIVE', 'VISIBLE', 129.0000, 149.0000, 84.0000, 'EUR', 'STANDARD',
    true, CURRENT_TIMESTAMP - INTERVAL '20 days', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO products (id, store_id, category_id, brand_id, name, slug, description, short_description, sku,
                      status, visibility, base_price, compare_at_price, cost_price, currency, tax_class,
                      track_inventory, published_at, created_at, updated_at, created_by)
VALUES (
    'b0000000-0000-0000-0000-000000000011',
    'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
    'a0000000-0000-0000-0000-000000000007',
    NULL,
    'Miel de lavande de Provence',
    'miel-de-lavande-de-provence',
    'Miel floral de lavande, récolté en Haute-Provence. Pot en verre 500 g.',
    'Miel de lavande, pot 500 g.',
    'EPIC-MIEL-009',
    'ACTIVE', 'VISIBLE', 16.0000, NULL, 8.0000, 'EUR', 'STANDARD',
    true, CURRENT_TIMESTAMP - INTERVAL '15 days', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO products (id, store_id, category_id, brand_id, name, slug, description, short_description, sku,
                      status, visibility, base_price, compare_at_price, cost_price, currency, tax_class,
                      track_inventory, published_at, created_at, updated_at, created_by)
VALUES (
    'b0000000-0000-0000-0000-000000000012',
    'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
    'a0000000-0000-0000-0000-000000000007',
    NULL,
    'Chocolat grand cru 70%',
    'chocolat-grand-cru-70',
    'Tablette de cacao d''Amérique centrale, torréfaction douce, 70 % de cacao. Barre 100 g.',
    'Chocolat noir 70 %, barre 100 g.',
    'EPIC-CHOC-010',
    'ACTIVE', 'VISIBLE', 5.9000, 7.5000, 2.8000, 'EUR', 'STANDARD',
    true, CURRENT_TIMESTAMP - INTERVAL '10 days', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO products (id, store_id, category_id, brand_id, name, slug, description, short_description, sku,
                      status, visibility, base_price, compare_at_price, cost_price, currency, tax_class,
                      track_inventory, published_at, created_at, updated_at, created_by)
VALUES (
    'b0000000-0000-0000-0000-000000000013',
    'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
    'a0000000-0000-0000-0000-000000000007',
    NULL,
    'Coffret de macarons (24 pièces)',
    'coffret-de-macarons-24-pieces',
    'Vingt-quatre macarons artisanaux aux douze parfums, galetage 48 h. Coffret 18 x 12 cm.',
    'Coffret 24 macarons, 12 parfums.',
    'EPIC-MACAR-011',
    'ACTIVE', 'VISIBLE', 34.0000, NULL, 18.0000, 'EUR', 'STANDARD',
    true, CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

-- Store 2: Atelier du Cuir (owner seller2) — Cuir & Maroquinerie
INSERT INTO products (id, store_id, category_id, brand_id, name, slug, description, short_description, sku,
                      status, visibility, base_price, compare_at_price, cost_price, currency, tax_class,
                      track_inventory, published_at, created_at, updated_at, created_by)
VALUES (
    'b0000000-0000-0000-0000-000000000014',
    'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
    'a0000000-0000-0000-0000-000000000005',
    'c0000000-0000-0000-0000-000000000002',
    'Portefeuille homme en cuir',
    'portefeuille-homme-en-cuir',
    'Portefeuille 6 cartes, cuir pleine fleur tanné végétal, coutures sellier à main.',
    'Portefeuille 6 cartes, coutures sellier.',
    'CUIS-PORTEF-003',
    'ACTIVE', 'VISIBLE', 95.0000, 115.0000, 52.0000, 'EUR', 'STANDARD',
    true, CURRENT_TIMESTAMP - INTERVAL '21 days', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '22222222-2222-2222-2222-222222222222')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO products (id, store_id, category_id, brand_id, name, slug, description, short_description, sku,
                      status, visibility, base_price, compare_at_price, cost_price, currency, tax_class,
                      track_inventory, published_at, created_at, updated_at, created_by)
VALUES (
    'b0000000-0000-0000-0000-000000000015',
    'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
    'a0000000-0000-0000-0000-000000000005',
    'c0000000-0000-0000-0000-000000000002',
    'Sac à dos en cuir végétal',
    'sac-a-dos-en-cuir-vegetal',
    'Sac à dos 18 L, cuir pleine fleur, dos matelassé, compartiment ordinateur 15 pouces.',
    'Sac à dos 18 L, compartiment ordinateur.',
    'CUIS-SACDOS-004',
    'ACTIVE', 'VISIBLE', 189.0000, NULL, 105.0000, 'EUR', 'STANDARD',
    true, CURRENT_TIMESTAMP - INTERVAL '12 days', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '22222222-2222-2222-2222-222222222222')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO products (id, store_id, category_id, brand_id, name, slug, description, short_description, sku,
                      status, visibility, base_price, compare_at_price, cost_price, currency, tax_class,
                      track_inventory, published_at, created_at, updated_at, created_by)
VALUES (
    'b0000000-0000-0000-0000-000000000016',
    'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
    'a0000000-0000-0000-0000-000000000005',
    'c0000000-0000-0000-0000-000000000002',
    'Porte-clés en cuir',
    'porte-clefs-en-cuir',
    'Porte-clés en cuir pleine fleur, 5 anneaux en acier inoxydable, gravé à la demande.',
    'Porte-clés 5 anneaux, gravure possible.',
    'CUIS-CLERES-005',
    'ACTIVE', 'VISIBLE', 19.9000, NULL, 9.0000, 'EUR', 'STANDARD',
    true, CURRENT_TIMESTAMP - INTERVAL '12 days', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '22222222-2222-2222-2222-222222222222')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO products (id, store_id, category_id, brand_id, name, slug, description, short_description, sku,
                      status, visibility, base_price, compare_at_price, cost_price, currency, tax_class,
                      track_inventory, published_at, created_at, updated_at, created_by)
VALUES (
    'b0000000-0000-0000-0000-000000000017',
    'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
    'a0000000-0000-0000-0000-000000000004',
    NULL,
    'Chemise oxford en coton bio',
    'chemise-oxford-en-coton-bio',
    'Chemise oxford, coton biologique 130 fils, col boutonné, manches longues. Coupé taille regular.',
    'Chemise oxford coton bio, col boutonné.',
    'CUIS-CHEM-006',
    'ACTIVE', 'VISIBLE', 59.0000, 75.0000, 28.0000, 'EUR', 'STANDARD',
    true, CURRENT_TIMESTAMP - INTERVAL '9 days', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '22222222-2222-2222-2222-222222222222')
ON CONFLICT (sku) DO NOTHING;

-- Store 2: Atelier du Cuir (owner seller2) — Maison & Art de la Table
INSERT INTO products (id, store_id, category_id, brand_id, name, slug, description, short_description, sku,
                      status, visibility, base_price, compare_at_price, cost_price, currency, tax_class,
                      track_inventory, published_at, created_at, updated_at, created_by)
VALUES (
    'b0000000-0000-0000-0000-000000000018',
    'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
    'a0000000-0000-0000-0000-000000000008',
    NULL,
    'Coupe en lin lavé (lot de 6)',
    'coupe-en-lin-lave-lot-de-6',
    'Lot de six coupes en lin lavé 100 %, taille 18 cm, teinte sable. Lavage à 30°C.',
    'Lot de 6 coupes en lin lavé, 18 cm.',
    'CUIS-COUPES-007',
    'ACTIVE', 'VISIBLE', 45.0000, NULL, 22.0000, 'EUR', 'STANDARD',
    true, CURRENT_TIMESTAMP - INTERVAL '4 days', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '22222222-2222-2222-2222-222222222222')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO products (id, store_id, category_id, brand_id, name, slug, description, short_description, sku,
                      status, visibility, base_price, compare_at_price, cost_price, currency, tax_class,
                      track_inventory, published_at, created_at, updated_at, created_by)
VALUES (
    'b0000000-0000-0000-0000-000000000019',
    'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
    'a0000000-0000-0000-0000-000000000008',
    NULL,
    'Nappe en lin (200x140 cm)',
    'nappe-en-lin-200x140',
    'Nappe en lin lavé 100 %, 200 x 140 cm, teinte terracotta, passepoil ton sur ton.',
    'Nappe lin lavé 200x140, teinte terracotta.',
    'CUIS-NAPPE-008',
    'ACTIVE', 'VISIBLE', 68.0000, 85.0000, 34.0000, 'EUR', 'STANDARD',
    true, CURRENT_TIMESTAMP - INTERVAL '4 days', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '22222222-2222-2222-2222-222222222222')
ON CONFLICT (sku) DO NOTHING;

-- Store 3: Boulangerie Provençale (owner seller1) — Pain, viennoiseries & douceurs
INSERT INTO products (id, store_id, category_id, brand_id, name, slug, description, short_description, sku,
                      status, visibility, base_price, compare_at_price, cost_price, currency, tax_class,
                      track_inventory, published_at, created_at, updated_at, created_by)
VALUES (
    'b0000000-0000-0000-0000-000000000020',
    'cccccccc-aaaa-bbbb-cccc-333333333333',
    'a0000000-0000-0000-0000-000000000006',
    NULL,
    'Boule de pain au levain (1 kg)',
    'boule-de-pain-au-levain',
    'Boule de 1 kg, farine de meule, levain naturel entretenu depuis 1987. Cuisson le matin même.',
    'Boule de pain au levain 1 kg.',
    'BOUL-BOULE-001',
    'ACTIVE', 'VISIBLE', 3.9000, NULL, 1.7000, 'EUR', 'STANDARD',
    true, CURRENT_TIMESTAMP - INTERVAL '3 days', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO products (id, store_id, category_id, brand_id, name, slug, description, short_description, sku,
                      status, visibility, base_price, compare_at_price, cost_price, currency, tax_class,
                      track_inventory, published_at, created_at, updated_at, created_by)
VALUES (
    'b0000000-0000-0000-0000-000000000021',
    'cccccccc-aaaa-bbbb-cccc-333333333333',
    'a0000000-0000-0000-0000-000000000006',
    NULL,
    'Escargots de pain (6 pcs)',
    'escargots-de-pain',
    'Escargots torsadés dorés au beurre, six pièces par sachet. Cuits à la commande.',
    'Escargots de pain, 6 pièces par sachet.',
    'BOUL-ESCARG-002',
    'ACTIVE', 'VISIBLE', 6.0000, NULL, 2.9000, 'EUR', 'STANDARD',
    true, CURRENT_TIMESTAMP - INTERVAL '3 days', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO products (id, store_id, category_id, brand_id, name, slug, description, short_description, sku,
                      status, visibility, base_price, compare_at_price, cost_price, currency, tax_class,
                      track_inventory, published_at, created_at, updated_at, created_by)
VALUES (
    'b0000000-0000-0000-0000-000000000022',
    'cccccccc-aaaa-bbbb-cccc-333333333333',
    'a0000000-0000-0000-0000-000000000006',
    NULL,
    'Pain au chocolat (2 pcs)',
    'pain-au-chocolat',
    'Deux pains au chocolat pétris au beurre AOP, chocolat noir 54 %. Cuisson le matin.',
    '2 pains au chocolat, beurre AOP.',
    'BOUL-CHOCOLAT-003',
    'ACTIVE', 'VISIBLE', 4.2000, NULL, 1.9000, 'EUR', 'STANDARD',
    true, CURRENT_TIMESTAMP - INTERVAL '3 days', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO products (id, store_id, category_id, brand_id, name, slug, description, short_description, sku,
                      status, visibility, base_price, compare_at_price, cost_price, currency, tax_class,
                      track_inventory, published_at, created_at, updated_at, created_by)
VALUES (
    'b0000000-0000-0000-0000-000000000023',
    'cccccccc-aaaa-bbbb-cccc-333333333333',
    'a0000000-0000-0000-0000-000000000007',
    NULL,
    'Tarte aux amandes de Valensole',
    'tarte-aux-amandes-de-valensole',
    'Pâte sablée, crème d''amandes de Valensole, amandes effilées caramélisées. Format individuel 12 cm.',
    'Tarte aux amandes, format 12 cm.',
    'BOUL-TARTE-004',
    'ACTIVE', 'VISIBLE', 7.5000, NULL, 3.4000, 'EUR', 'STANDARD',
    true, CURRENT_TIMESTAMP - INTERVAL '2 days', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO products (id, store_id, category_id, brand_id, name, slug, description, short_description, sku,
                      status, visibility, base_price, compare_at_price, cost_price, currency, tax_class,
                      track_inventory, published_at, created_at, updated_at, created_by)
VALUES (
    'b0000000-0000-0000-0000-000000000024',
    'cccccccc-aaaa-bbbb-cccc-333333333333',
    'a0000000-0000-0000-0000-000000000007',
    NULL,
    'Calisson d''Avignon (100 g)',
    'calisson-d-avignon',
    'Calissons à l''abricot, amandes et miel, pâte légère. Boîte de 100 g.',
    'Calissons d''Avignon, boîte 100 g.',
    'BOUL-CALIS-005',
    'ACTIVE', 'VISIBLE', 8.9000, NULL, 4.1000, 'EUR', 'STANDARD',
    true, CURRENT_TIMESTAMP - INTERVAL '2 days', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO products (id, store_id, category_id, brand_id, name, slug, description, short_description, sku,
                      status, visibility, base_price, compare_at_price, cost_price, currency, tax_class,
                      track_inventory, published_at, created_at, updated_at, created_by)
VALUES (
    'b0000000-0000-0000-0000-000000000025',
    'cccccccc-aaaa-bbbb-cccc-333333333333',
    'a0000000-0000-0000-0000-000000000006',
    NULL,
    'Café de Paris moulu (250 g)',
    'cafe-de-paris-moulu',
    'Mélange de trois cafés arabica et robusta, moulu medium pour moka et filtre. Sachet 250 g.',
    'Café de Paris moulu 250 g.',
    'BOUL-CAFE-006',
    'ACTIVE', 'VISIBLE', 6.5000, NULL, 3.6000, 'EUR', 'STANDARD',
    true, CURRENT_TIMESTAMP - INTERVAL '2 days', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO products (id, store_id, category_id, brand_id, name, slug, description, short_description, sku,
                      status, visibility, base_price, compare_at_price, cost_price, currency, tax_class,
                      track_inventory, published_at, created_at, updated_at, created_by)
VALUES (
    'b0000000-0000-0000-0000-000000000026',
    'cccccccc-aaaa-bbbb-cccc-333333333333',
    'a0000000-0000-0000-0000-000000000007',
    NULL,
    'Coffret pâtisseries (12 pièces)',
    'coffret-patissieres',
    'Douze pièces de pâtisserie du jour (tartelettes, financier, mignardises) présentées en coffret.',
    'Coffret 12 pièces de pâtisserie du jour.',
    'BOUL-COFFRET-007',
    'ACTIVE', 'VISIBLE', 28.0000, 34.0000, 15.0000, 'EUR', 'STANDARD',
    true, CURRENT_TIMESTAMP - INTERVAL '1 day', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

-- P27–P30 (final batch to reach ≥30 products)
INSERT INTO products (id, store_id, category_id, brand_id, name, slug, description, short_description, sku,
                      status, visibility, base_price, compare_at_price, cost_price, currency, tax_class,
                      track_inventory, published_at, created_at, updated_at, created_by)
VALUES (
    'b0000000-0000-0000-0000-000000000027',
    'cccccccc-aaaa-bbbb-cccc-333333333333',
    'a0000000-0000-0000-0000-000000000006',
    NULL,
    'Brioche nature (lot de 2)',
    'brioche-nature-lot-de-2',
    'Deux brioches nature au beurre AOP, moelleuses, à partager. Cuisson le matin.',
    '2 brioches nature, beurre AOP.',
    'BOUL-BRIOCHE-008',
    'ACTIVE', 'VISIBLE', 5.4000, NULL, 2.4000, 'EUR', 'STANDARD',
    true, CURRENT_TIMESTAMP - INTERVAL '1 day', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO products (id, store_id, category_id, brand_id, name, slug, description, short_description, sku,
                      status, visibility, base_price, compare_at_price, cost_price, currency, tax_class,
                      track_inventory, published_at, created_at, updated_at, created_by)
VALUES (
    'b0000000-0000-0000-0000-000000000028',
    'cccccccc-aaaa-bbbb-cccc-333333333333',
    'a0000000-0000-0000-0000-000000000001',
    NULL,
    'Marmelade de figues',
    'marmelade-de-figues',
    'Marmelade de figues fraîches de Provence, recette de grand-mère. Pot 380 g.',
    'Marmelade de figues, pot 380 g.',
    'BOUL-FIGUE-009',
    'ACTIVE', 'VISIBLE', 9.8000, NULL, 4.7000, 'EUR', 'STANDARD',
    true, CURRENT_TIMESTAMP - INTERVAL '1 day', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO products (id, store_id, category_id, brand_id, name, slug, description, short_description, sku,
                      status, visibility, base_price, compare_at_price, cost_price, currency, tax_class,
                      track_inventory, published_at, created_at, updated_at, created_by)
VALUES (
    'b0000000-0000-0000-0000-000000000029',
    'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
    'a0000000-0000-0000-0000-000000000004',
    NULL,
    'Sweat à capuche en coton',
    'sweat-a-capuche-en-coton',
    'Sweat à capuche en coton bio 400 g/m², coupe oversize, doublure molletonnée.',
    'Sweat à capuche bio, coupe oversize.',
    'CUIS-SWEAT-009',
    'ACTIVE', 'VISIBLE', 79.0000, 95.0000, 38.0000, 'EUR', 'STANDARD',
    true, CURRENT_TIMESTAMP - INTERVAL '6 days', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '22222222-2222-2222-2222-222222222222')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO products (id, store_id, category_id, brand_id, name, slug, description, short_description, sku,
                      status, visibility, base_price, compare_at_price, cost_price, currency, tax_class,
                      track_inventory, published_at, created_at, updated_at, created_by)
VALUES (
    'b0000000-0000-0000-0000-000000000030',
    'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
    'a0000000-0000-0000-0000-000000000008',
    NULL,
    'Tasse en céramique (x4)',
    'tasse-en-ceramique-x4',
    'Lot de quatre tasses en céramique émaillée, 300 ml, teintes terre, sable, olive et crème.',
    '4 tasses céramique 300 ml.',
    'CUIS-TASSES-010',
    'ACTIVE', 'VISIBLE', 42.0000, NULL, 20.0000, 'EUR', 'STANDARD',
    true, CURRENT_TIMESTAMP - INTERVAL '6 days', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '22222222-2222-2222-2222-222222222222')
ON CONFLICT (sku) DO NOTHING;

-- ==================== VARIANTS ====================
-- Default variant for P1 (cheese)
INSERT INTO product_variants (id, product_id, sku, name, price, compare_at_price, cost_price,
                              position, inventory_quantity, inventory_policy, is_default, status,
                              created_at, updated_at, created_by)
VALUES (
    'd0000000-0000-0000-0000-000000000001',
    'b0000000-0000-0000-0000-000000000001',
    'EPIC-CHEVRE-001-0',
    'Standard 400 g',
    14.9000, 18.0000, 9.5000,
    0, 25, 'DENY', true, 'ACTIVE',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

-- P2 (wine) default variant
INSERT INTO product_variants (id, product_id, sku, name, price, compare_at_price, cost_price,
                              position, inventory_quantity, inventory_policy, is_default, status,
                              created_at, updated_at, created_by)
VALUES (
    'd0000000-0000-0000-0000-000000000002',
    'b0000000-0000-0000-0000-000000000002',
    'EPIC-VINR-002-0',
    '75 cl',
    24.5000, NULL, 14.0000,
    0, 60, 'DENY', true, 'ACTIVE',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

-- P3 (charcuterie) default variant
INSERT INTO product_variants (id, product_id, sku, name, price, compare_at_price, cost_price,
                              position, inventory_quantity, inventory_policy, is_default, status,
                              created_at, updated_at, created_by)
VALUES (
    'd0000000-0000-0000-0000-000000000003',
    'b0000000-0000-0000-0000-000000000003',
    'EPIC-CHARC-003-0',
    'Coffret 600 g',
    32.0000, 38.0000, 21.0000,
    0, 15, 'DENY', true, 'ACTIVE',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

-- P4 (belt): size variants S / M / L
INSERT INTO product_variants (id, product_id, sku, name, price, compare_at_price, cost_price,
                              position, inventory_quantity, inventory_policy, is_default, status,
                              created_at, updated_at, created_by)
VALUES (
    'd0000000-0000-0000-0000-000000000004',
    'b0000000-0000-0000-0000-000000000004',
    'CUIS-CEINT-001-S',
    'Taille S (70-80 cm)',
    74.9000, NULL, 38.0000,
    0, 12, 'DENY', false, 'ACTIVE',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '22222222-2222-2222-2222-222222222222')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO product_variants (id, product_id, sku, name, price, compare_at_price, cost_price,
                              position, inventory_quantity, inventory_policy, is_default, status,
                              created_at, updated_at, created_by)
VALUES (
    'd0000000-0000-0000-0000-000000000005',
    'b0000000-0000-0000-0000-000000000004',
    'CUIS-CEINT-001-M',
    'Taille M (80-95 cm)',
    79.9000, NULL, 42.0000,
    1, 20, 'DENY', true, 'ACTIVE',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '22222222-2222-2222-2222-222222222222')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO product_variants (id, product_id, sku, name, price, compare_at_price, cost_price,
                              position, inventory_quantity, inventory_policy, is_default, status,
                              created_at, updated_at, created_by)
VALUES (
    'd0000000-0000-0000-0000-000000000006',
    'b0000000-0000-0000-0000-000000000004',
    'CUIS-CEINT-001-L',
    'Taille L (95-110 cm)',
    84.9000, NULL, 44.0000,
    2, 8, 'DENY', false, 'ACTIVE',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '22222222-2222-2222-2222-222222222222')
ON CONFLICT (sku) DO NOTHING;

-- P5 (bag) default variant
INSERT INTO product_variants (id, product_id, sku, name, price, compare_at_price, cost_price,
                              position, inventory_quantity, inventory_policy, is_default, status,
                              created_at, updated_at, created_by)
VALUES (
    'd0000000-0000-0000-0000-000000000007',
    'b0000000-0000-0000-0000-000000000005',
    'CUIS-SAC-002-0',
    'Standard',
    149.0000, 175.0000, 89.0000,
    0, 6, 'DENY', true, 'ACTIVE',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '22222222-2222-2222-2222-222222222222')
ON CONFLICT (sku) DO NOTHING;

-- Default variants for P6–P13 (Store 1)
INSERT INTO product_variants (id, product_id, sku, name, price, compare_at_price, cost_price,
                              position, inventory_quantity, inventory_policy, is_default, status,
                              created_at, updated_at, created_by)
VALUES (
    'd0000000-0000-0000-0000-000000000008',
    'b0000000-0000-0000-0000-000000000006',
    'EPIC-HUILE-004-0',
    'Standard 75 cl',
    12.5000, NULL, 7.2000,
    0, 40, 'DENY', true, 'ACTIVE',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO product_variants (id, product_id, sku, name, price, compare_at_price, cost_price,
                              position, inventory_quantity, inventory_policy, is_default, status,
                              created_at, updated_at, created_by)
VALUES (
    'd0000000-0000-0000-0000-000000000009',
    'b0000000-0000-0000-0000-000000000007',
    'EPIC-PAIN-005-0',
    'Standard',
    4.8000, NULL, 2.1000,
    0, 30, 'DENY', true, 'ACTIVE',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO product_variants (id, product_id, sku, name, price, compare_at_price, cost_price,
                              position, inventory_quantity, inventory_policy, is_default, status,
                              created_at, updated_at, created_by)
VALUES (
    'd0000000-0000-0000-0000-000000000010',
    'b0000000-0000-0000-0000-000000000008',
    'EPIC-CROIS-006-0',
    'Standard (6 pcs)',
    9.6000, 11.0000, 4.5000,
    0, 22, 'DENY', true, 'ACTIVE',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO product_variants (id, product_id, sku, name, price, compare_at_price, cost_price,
                              position, inventory_quantity, inventory_policy, is_default, status,
                              created_at, updated_at, created_by)
VALUES (
    'd0000000-0000-0000-0000-000000000011',
    'b0000000-0000-0000-0000-000000000009',
    'EPIC-VINB-007-0',
    '75 cl',
    19.9000, NULL, 11.5000,
    0, 48, 'DENY', true, 'ACTIVE',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO product_variants (id, product_id, sku, name, price, compare_at_price, cost_price,
                              position, inventory_quantity, inventory_policy, is_default, status,
                              created_at, updated_at, created_by)
VALUES (
    'd0000000-0000-0000-0000-000000000012',
    'b0000000-0000-0000-0000-000000000010',
    'EPIC-COFFR-008-0',
    'Standard',
    129.0000, 149.0000, 84.0000,
    0, 15, 'DENY', true, 'ACTIVE',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO product_variants (id, product_id, sku, name, price, compare_at_price, cost_price,
                              position, inventory_quantity, inventory_policy, is_default, status,
                              created_at, updated_at, created_by)
VALUES (
    'd0000000-0000-0000-0000-000000000013',
    'b0000000-0000-0000-0000-000000000011',
    'EPIC-MIEL-009-0',
    '500 g',
    16.0000, NULL, 8.0000,
    0, 35, 'DENY', true, 'ACTIVE',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO product_variants (id, product_id, sku, name, price, compare_at_price, cost_price,
                              position, inventory_quantity, inventory_policy, is_default, status,
                              created_at, updated_at, created_by)
VALUES (
    'd0000000-0000-0000-0000-000000000014',
    'b0000000-0000-0000-0000-000000000012',
    'EPIC-CHOC-010-0',
    '100 g',
    5.9000, 7.5000, 2.8000,
    0, 80, 'DENY', true, 'ACTIVE',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO product_variants (id, product_id, sku, name, price, compare_at_price, cost_price,
                              position, inventory_quantity, inventory_policy, is_default, status,
                              created_at, updated_at, created_by)
VALUES (
    'd0000000-0000-0000-0000-000000000015',
    'b0000000-0000-0000-0000-000000000013',
    'EPIC-MACAR-011-0',
    'Standard (24 pcs)',
    34.0000, NULL, 18.0000,
    0, 18, 'DENY', true, 'ACTIVE',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

-- Default variants for P14–P19 (Store 2)
INSERT INTO product_variants (id, product_id, sku, name, price, compare_at_price, cost_price,
                              position, inventory_quantity, inventory_policy, is_default, status,
                              created_at, updated_at, created_by)
VALUES (
    'd0000000-0000-0000-0000-000000000016',
    'b0000000-0000-0000-0000-000000000014',
    'CUIS-PORTEF-003-0',
    'Standard',
    95.0000, 115.0000, 52.0000,
    0, 25, 'DENY', true, 'ACTIVE',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '22222222-2222-2222-2222-222222222222')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO product_variants (id, product_id, sku, name, price, compare_at_price, cost_price,
                              position, inventory_quantity, inventory_policy, is_default, status,
                              created_at, updated_at, created_by)
VALUES (
    'd0000000-0000-0000-0000-000000000017',
    'b0000000-0000-0000-0000-000000000015',
    'CUIS-SACDOS-004-0',
    'Standard 18 L',
    189.0000, NULL, 105.0000,
    0, 10, 'DENY', true, 'ACTIVE',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '22222222-2222-2222-2222-222222222222')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO product_variants (id, product_id, sku, name, price, compare_at_price, cost_price,
                              position, inventory_quantity, inventory_policy, is_default, status,
                              created_at, updated_at, created_by)
VALUES (
    'd0000000-0000-0000-0000-000000000018',
    'b0000000-0000-0000-0000-000000000016',
    'CUIS-CLERES-005-0',
    'Standard',
    19.9000, NULL, 9.0000,
    0, 50, 'DENY', true, 'ACTIVE',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '22222222-2222-2222-2222-222222222222')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO product_variants (id, product_id, sku, name, price, compare_at_price, cost_price,
                              position, inventory_quantity, inventory_policy, is_default, status,
                              created_at, updated_at, created_by)
VALUES (
    'd0000000-0000-0000-0000-000000000019',
    'b0000000-0000-0000-0000-000000000017',
    'CUIS-CHEM-006-0',
    'Standard',
    59.0000, 75.0000, 28.0000,
    0, 32, 'DENY', true, 'ACTIVE',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '22222222-2222-2222-2222-222222222222')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO product_variants (id, product_id, sku, name, price, compare_at_price, cost_price,
                              position, inventory_quantity, inventory_policy, is_default, status,
                              created_at, updated_at, created_by)
VALUES (
    'd0000000-0000-0000-0000-000000000020',
    'b0000000-0000-0000-0000-000000000018',
    'CUIS-COUPES-007-0',
    'Standard (6 pcs)',
    45.0000, NULL, 22.0000,
    0, 28, 'DENY', true, 'ACTIVE',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '22222222-2222-2222-2222-222222222222')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO product_variants (id, product_id, sku, name, price, compare_at_price, cost_price,
                              position, inventory_quantity, inventory_policy, is_default, status,
                              created_at, updated_at, created_by)
VALUES (
    'd0000000-0000-0000-0000-000000000021',
    'b0000000-0000-0000-0000-000000000019',
    'CUIS-NAPPE-008-0',
    'Standard 200x140',
    68.0000, 85.0000, 34.0000,
    0, 20, 'DENY', true, 'ACTIVE',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '22222222-2222-2222-2222-222222222222')
ON CONFLICT (sku) DO NOTHING;

-- Default variants for P20–P28 (Store 3: Boulangerie)
INSERT INTO product_variants (id, product_id, sku, name, price, compare_at_price, cost_price,
                              position, inventory_quantity, inventory_policy, is_default, status,
                              created_at, updated_at, created_by)
VALUES (
    'd0000000-0000-0000-0000-000000000022',
    'b0000000-0000-0000-0000-000000000020',
    'BOUL-BOULE-001-0',
    'Standard 1 kg',
    3.9000, NULL, 1.7000,
    0, 45, 'DENY', true, 'ACTIVE',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO product_variants (id, product_id, sku, name, price, compare_at_price, cost_price,
                              position, inventory_quantity, inventory_policy, is_default, status,
                              created_at, updated_at, created_by)
VALUES (
    'd0000000-0000-0000-0000-000000000023',
    'b0000000-0000-0000-0000-000000000021',
    'BOUL-ESCARG-002-0',
    'Standard (6 pcs)',
    6.0000, NULL, 2.9000,
    0, 40, 'DENY', true, 'ACTIVE',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO product_variants (id, product_id, sku, name, price, compare_at_price, cost_price,
                              position, inventory_quantity, inventory_policy, is_default, status,
                              created_at, updated_at, created_by)
VALUES (
    'd0000000-0000-0000-0000-000000000024',
    'b0000000-0000-0000-0000-000000000022',
    'BOUL-CHOCOLAT-003-0',
    'Standard (2 pcs)',
    4.2000, NULL, 1.9000,
    0, 60, 'DENY', true, 'ACTIVE',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO product_variants (id, product_id, sku, name, price, compare_at_price, cost_price,
                              position, inventory_quantity, inventory_policy, is_default, status,
                              created_at, updated_at, created_by)
VALUES (
    'd0000000-0000-0000-0000-000000000025',
    'b0000000-0000-0000-0000-000000000023',
    'BOUL-TARTE-004-0',
    'Standard 12 cm',
    7.5000, NULL, 3.4000,
    0, 25, 'DENY', true, 'ACTIVE',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO product_variants (id, product_id, sku, name, price, compare_at_price, cost_price,
                              position, inventory_quantity, inventory_policy, is_default, status,
                              created_at, updated_at, created_by)
VALUES (
    'd0000000-0000-0000-0000-000000000026',
    'b0000000-0000-0000-0000-000000000024',
    'BOUL-CALIS-005-0',
    '100 g',
    8.9000, NULL, 4.1000,
    0, 30, 'DENY', true, 'ACTIVE',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO product_variants (id, product_id, sku, name, price, compare_at_price, cost_price,
                              position, inventory_quantity, inventory_policy, is_default, status,
                              created_at, updated_at, created_by)
VALUES (
    'd0000000-0000-0000-0000-000000000027',
    'b0000000-0000-0000-0000-000000000025',
    'BOUL-CAFE-006-0',
    '250 g',
    6.5000, NULL, 3.6000,
    0, 55, 'DENY', true, 'ACTIVE',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO product_variants (id, product_id, sku, name, price, compare_at_price, cost_price,
                              position, inventory_quantity, inventory_policy, is_default, status,
                              created_at, updated_at, created_by)
VALUES (
    'd0000000-0000-0000-0000-000000000028',
    'b0000000-0000-0000-0000-000000000026',
    'BOUL-COFFRET-007-0',
    'Standard (12 pcs)',
    28.0000, 34.0000, 15.0000,
    0, 12, 'DENY', true, 'ACTIVE',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO product_variants (id, product_id, sku, name, price, compare_at_price, cost_price,
                              position, inventory_quantity, inventory_policy, is_default, status,
                              created_at, updated_at, created_by)
VALUES (
    'd0000000-0000-0000-0000-000000000029',
    'b0000000-0000-0000-0000-000000000027',
    'BOUL-BRIOCHE-008-0',
    'Standard (2 pcs)',
    5.4000, NULL, 2.4000,
    0, 48, 'DENY', true, 'ACTIVE',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

-- Default variants for P28–P30 (Marmelade figues, Sweat, Tasses)
INSERT INTO product_variants (id, product_id, sku, name, price, compare_at_price, cost_price,
                              position, inventory_quantity, inventory_policy, is_default, status,
                              created_at, updated_at, created_by)
VALUES (
    'd0000000-0000-0000-0000-000000000030',
    'b0000000-0000-0000-0000-000000000028',
    'BOUL-FIGUE-009-0',
    '380 g',
    9.8000, NULL, 4.7000,
    0, 35, 'DENY', true, 'ACTIVE',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '11111111-1111-1111-1111-111111111111')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO product_variants (id, product_id, sku, name, price, compare_at_price, cost_price,
                              position, inventory_quantity, inventory_policy, is_default, status,
                              created_at, updated_at, created_by)
VALUES (
    'd0000000-0000-0000-0000-000000000031',
    'b0000000-0000-0000-0000-000000000029',
    'CUIS-SWEAT-009-0',
    'Standard',
    79.0000, 95.0000, 38.0000,
    0, 30, 'DENY', true, 'ACTIVE',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '22222222-2222-2222-2222-222222222222')
ON CONFLICT (sku) DO NOTHING;

INSERT INTO product_variants (id, product_id, sku, name, price, compare_at_price, cost_price,
                              position, inventory_quantity, inventory_policy, is_default, status,
                              created_at, updated_at, created_by)
VALUES (
    'd0000000-0000-0000-0000-000000000032',
    'b0000000-0000-0000-0000-000000000030',
    'CUIS-TASSES-010-0',
    'Standard (x4)',
    42.0000, NULL, 20.0000,
    0, 24, 'DENY', true, 'ACTIVE',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
    '22222222-2222-2222-2222-222222222222')
ON CONFLICT (sku) DO NOTHING;

-- ==================== PRODUCT IMAGES ====================
INSERT INTO product_images (id, product_id, url, alt_text, position, is_main, created_at, updated_at)
VALUES (
    'e0000000-0000-0000-0000-000000000001',
    'b0000000-0000-0000-0000-000000000001',
    'https://images.unsplash.com/photo-1619740950802-e3d9c2f3e8f7?w=800',
    'Fromage de chèvre affiné', 0, true,
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT DO NOTHING;

INSERT INTO product_images (id, product_id, url, alt_text, position, is_main, created_at, updated_at)
VALUES (
    'e0000000-0000-0000-0000-000000000002',
    'b0000000-0000-0000-0000-000000000004',
    'https://images.unsplash.com/photo-1553300766-3b436b38f264?w=800',
    'Ceinture en cuir pleine fleur, boucle laiton', 0, true,
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT DO NOTHING;