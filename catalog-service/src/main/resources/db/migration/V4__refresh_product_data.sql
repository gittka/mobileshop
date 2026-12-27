-- Migration V3: Fix product names and add product images for demo data

-- 1. Fix product names that were set as slugs in V2
UPDATE products SET name = 'Fromage de chèvre affiné' WHERE id = 'b0000000-0000-0000-0000-000000000001';
UPDATE products SET name = 'Coffret de charcuterie artisanale' WHERE id = 'b0000000-0000-0000-0000-000000000003';
UPDATE products SET name = 'Huile d''olive vierge extra' WHERE id = 'b0000000-0000-0000-0000-000000000006';
UPDATE products SET name = 'Pain de campagne au levain' WHERE id = 'b0000000-0000-0000-0000-000000000007';
UPDATE products SET name = 'Coffret de croissants au beurre AOP' WHERE id = 'b0000000-0000-0000-0000-000000000008';
UPDATE products SET name = 'Miel de lavande de Provence' WHERE id = 'b0000000-0000-0000-0000-000000000011';
UPDATE products SET name = 'Chocolat grand cru 70%' WHERE id = 'b0000000-0000-0000-0000-000000000012';
UPDATE products SET name = 'Coffret de macarons (24 pièces)' WHERE id = 'b0000000-0000-0000-0000-000000000013';
UPDATE products SET name = 'Chemise Oxford en coton bio' WHERE id = 'b0000000-0000-0000-0000-000000000017';
UPDATE products SET name = 'Coupe en lin lavé (lot de 6)' WHERE id = 'b0000000-0000-0000-0000-000000000018';
UPDATE products SET name = 'Nappe en lin (200x140)' WHERE id = 'b0000000-0000-0000-0000-000000000019';
UPDATE products SET name = 'Boule de pain au levain (1 kg)' WHERE id = 'b0000000-0000-0000-0000-000000000020';
UPDATE products SET name = 'Escargots de pain (Spécialité)' WHERE id = 'b0000000-0000-0000-0000-000000000021';
UPDATE products SET name = 'Pain au chocolat' WHERE id = 'b0000000-0000-0000-0000-000000000022';
UPDATE products SET name = 'Tarte aux amandes de Valensole' WHERE id = 'b0000000-0000-0000-0000-000000000023';
UPDATE products SET name = 'Calisson d''Avignon (100 g)' WHERE id = 'b0000000-0000-0000-0000-000000000024';
UPDATE products SET name = 'Café de Paris moulu (250 g)' WHERE id = 'b0000000-0000-0000-0000-000000000025';
UPDATE products SET name = 'Coffret pâtissières' WHERE id = 'b0000000-0000-0000-0000-000000000026';
UPDATE products SET name = 'Brioche nature (lot de 2)' WHERE id = 'b0000000-0000-0000-0000-000000000027';
UPDATE products SET name = 'Marmelade de figues' WHERE id = 'b0000000-0000-0000-0000-000000000028';
UPDATE products SET name = 'Sweat à capuche en coton' WHERE id = 'b0000000-0000-0000-0000-000000000029';
UPDATE products SET name = 'Tasse en céramique (x4)' WHERE id = 'b0000000-0000-0000-0000-000000000030';

-- 2. Add product images
-- Use more reliable Unsplash IDs and add ?auto=format&fit=crop&q=80
INSERT INTO product_images (id, product_id, url, alt_text, position, is_main) VALUES
-- Fromage
(uuid_generate_v4(), 'b0000000-0000-0000-0000-000000000001', 'https://images.unsplash.com/photo-1452195100486-9cc805987862?auto=format&fit=crop&w=800&q=80', 'Fromage de chèvre', 0, true),
-- Rouge du Domaine
(uuid_generate_v4(), 'b0000000-0000-0000-0000-000000000002', 'https://images.unsplash.com/photo-1510812431401-41d2bd2722f3?auto=format&fit=crop&w=800&q=80', 'Vin rouge', 0, true),
-- Charcuterie
(uuid_generate_v4(), 'b0000000-0000-0000-0000-000000000003', 'https://images.unsplash.com/photo-1544077960-604201fe74bc?auto=format&fit=crop&w=800&q=80', 'Charcuterie', 0, true),
-- Ceinture
(uuid_generate_v4(), 'b0000000-0000-0000-0000-000000000004', 'https://images.unsplash.com/photo-1614165933390-a0770570498b?auto=format&fit=crop&w=800&q=80', 'Ceinture en cuir', 0, true),
-- Sac à main
(uuid_generate_v4(), 'b0000000-0000-0000-0000-000000000005', 'https://images.unsplash.com/photo-1584917865442-de89df76afd3?auto=format&fit=crop&w=800&q=80', 'Sac à main', 0, true),
-- Huile d''olive
(uuid_generate_v4(), 'b0000000-0000-0000-0000-000000000006', 'https://images.unsplash.com/photo-1474979266404-7eaacbcd87c5?auto=format&fit=crop&w=800&q=80', 'Huile d olive', 0, true),
-- Pain de campagne
(uuid_generate_v4(), 'b0000000-0000-0000-0000-000000000007', 'https://images.unsplash.com/photo-1549931319-a545dcf3bc73?auto=format&fit=crop&w=800&q=80', 'Pain de campagne', 0, true),
-- Croissants
(uuid_generate_v4(), 'b0000000-0000-0000-0000-000000000008', 'https://images.unsplash.com/photo-1555507036-ab1f4038808a?auto=format&fit=crop&w=800&q=80', 'Croissants', 0, true),
-- Blanc du Domaine
(uuid_generate_v4(), 'b0000000-0000-0000-0000-000000000009', 'https://images.unsplash.com/photo-1584916201218-f4242ceb4809?auto=format&fit=crop&w=800&q=80', 'Vin blanc', 0, true),
-- Coffret vins
(uuid_generate_v4(), 'b0000000-0000-0000-0000-000000000010', 'https://images.unsplash.com/photo-1506377247377-2a5b3b417ebb?auto=format&fit=crop&w=800&q=80', 'Coffret vins', 0, true),
-- Miel
(uuid_generate_v4(), 'b0000000-0000-0000-0000-000000000011', 'https://images.unsplash.com/photo-1587049352846-4a222e784d38?auto=format&fit=crop&w=800&q=80', 'Miel', 0, true),
-- Chocolat
(uuid_generate_v4(), 'b0000000-0000-0000-0000-000000000012', 'https://images.unsplash.com/photo-1606312619070-d48b4c652a52?auto=format&fit=crop&w=800&q=80', 'Chocolat', 0, true),
-- Macarons
(uuid_generate_v4(), 'b0000000-0000-0000-0000-000000000013', 'https://images.unsplash.com/photo-1569864358642-9d16197022c3?auto=format&fit=crop&w=800&q=80', 'Macarons', 0, true),
-- Portefeuille
(uuid_generate_v4(), 'b0000000-0000-0000-0000-000000000014', 'https://images.unsplash.com/photo-1627123424574-724758594e93?auto=format&fit=crop&w=800&q=80', 'Portefeuille', 0, true),
-- Sac à dos
(uuid_generate_v4(), 'b0000000-0000-0000-0000-000000000015', 'https://images.unsplash.com/photo-1553062407-98eeb64c6a62?auto=format&fit=crop&w=800&q=80', 'Sac à dos', 0, true),
-- Porte-clés
(uuid_generate_v4(), 'b0000000-0000-0000-0000-000000000016', 'https://images.unsplash.com/photo-1531938716357-224c16b5ace3?auto=format&fit=crop&w=800&q=80', 'Porte-clés', 0, true),
-- Chemise
(uuid_generate_v4(), 'b0000000-0000-0000-0000-000000000017', 'https://images.unsplash.com/photo-1596755094514-f87e34085b2c?auto=format&fit=crop&w=800&q=80', 'Chemise', 0, true),
-- Coupes
(uuid_generate_v4(), 'b0000000-0000-0000-0000-000000000018', 'https://images.unsplash.com/photo-1610701596007-11502861ecaa?auto=format&fit=crop&w=800&q=80', 'Linge de maison', 0, true),
-- Nappe
(uuid_generate_v4(), 'b0000000-0000-0000-0000-000000000019', 'https://images.unsplash.com/photo-1605330386221-5079a29e46a9?auto=format&fit=crop&w=800&q=80', 'Nappe en lin', 0, true),
-- Boule de pain
(uuid_generate_v4(), 'b0000000-0000-0000-0000-000000000020', 'https://images.unsplash.com/photo-1509440159596-0249088772ff?auto=format&fit=crop&w=800&q=80', 'Boule de pain', 0, true),
-- Escargots
(uuid_generate_v4(), 'b0000000-0000-0000-0000-000000000021', 'https://images.unsplash.com/photo-1594911772125-07fc7a2d8d9f?auto=format&fit=crop&w=800&q=80', 'Pain artisanal', 0, true),
-- Pain au chocolat
(uuid_generate_v4(), 'b0000000-0000-0000-0000-000000000022', 'https://images.unsplash.com/photo-1608198093002-ad4e005484ec?auto=format&fit=crop&w=800&q=80', 'Pain au chocolat', 0, true),
-- Tarte
(uuid_generate_v4(), 'b0000000-0000-0000-0000-000000000023', 'https://images.unsplash.com/photo-1519915028121-75194a077fe9?auto=format&fit=crop&w=800&q=80', 'Tarte sucrée', 0, true),
-- Calisson
(uuid_generate_v4(), 'b0000000-0000-0000-0000-000000000024', 'https://images.unsplash.com/photo-1528975604071-b4daaf52426e?auto=format&fit=crop&w=800&q=80', 'Confiseries', 0, true),
-- Café
(uuid_generate_v4(), 'b0000000-0000-0000-0000-000000000025', 'https://images.unsplash.com/photo-1559056199-641a0ac8b55e?auto=format&fit=crop&w=800&q=80', 'Café moulu', 0, true),
-- Coffret pâtissières
(uuid_generate_v4(), 'b0000000-0000-0000-0000-000000000026', 'https://images.unsplash.com/photo-1481391319762-47dff72954d9?auto=format&fit=crop&w=800&q=80', 'Pâtisseries', 0, true),
-- Brioche
(uuid_generate_v4(), 'b0000000-0000-0000-0000-000000000027', 'https://images.unsplash.com/photo-1600104313219-482a09c256a4?auto=format&fit=crop&w=800&q=80', 'Brioche', 0, true),
-- Marmelade
(uuid_generate_v4(), 'b0000000-0000-0000-0000-000000000028', 'https://images.unsplash.com/photo-1622322062637-234b6938927f?auto=format&fit=crop&w=800&q=80', 'Marmelade', 0, true),
-- Sweat
(uuid_generate_v4(), 'b0000000-0000-0000-0000-000000000029', 'https://images.unsplash.com/photo-1556821840-3a63f95609a7?auto=format&fit=crop&w=800&q=80', 'Vêtement coton', 0, true),
-- Tasse
(uuid_generate_v4(), 'b0000000-0000-0000-0000-000000000030', 'https://images.unsplash.com/photo-1520970014086-2208dfe47552?auto=format&fit=crop&w=800&q=80', 'Céramique', 0, true);

-- 3. Stagger createdAt to make "New Arrivals" section different
UPDATE products SET created_at = CURRENT_TIMESTAMP - INTERVAL '1 hour' WHERE id = 'b0000000-0000-0000-0000-000000000029';
UPDATE products SET created_at = CURRENT_TIMESTAMP - INTERVAL '2 hours' WHERE id = 'b0000000-0000-0000-0000-000000000028';
UPDATE products SET created_at = CURRENT_TIMESTAMP - INTERVAL '3 hours' WHERE id = 'b0000000-0000-0000-0000-000000000027';
UPDATE products SET created_at = CURRENT_TIMESTAMP - INTERVAL '4 hours' WHERE id = 'b0000000-0000-0000-0000-000000000026';
UPDATE products SET created_at = CURRENT_TIMESTAMP - INTERVAL '5 hours' WHERE id = 'b0000000-0000-0000-0000-000000000025';
UPDATE products SET created_at = CURRENT_TIMESTAMP - INTERVAL '6 hours' WHERE id = 'b0000000-0000-0000-0000-000000000024';
UPDATE products SET created_at = CURRENT_TIMESTAMP - INTERVAL '7 hours' WHERE id = 'b0000000-0000-0000-0000-000000000023';
UPDATE products SET created_at = CURRENT_TIMESTAMP - INTERVAL '8 hours' WHERE id = 'b0000000-0000-0000-0000-000000000022';

