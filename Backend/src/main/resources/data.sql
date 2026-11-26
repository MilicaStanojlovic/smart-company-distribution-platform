INSERT INTO user_accounts (id, email, password, status, role, activated, password_changed)
VALUES
    (3, 'm@m.m', '$2a$12$MCb/cX7PwfhBOHufN9r4quU.lX3xwfFOSRPNB13f6zfaHl51LMS.W', 'ACTIVE', 'CUSTOMER', true, true), -- password: eo123
    (4, 'ana.anic@example.com', '$2a$12$MCb/cX7PwfhBOHufN9r4quU.lX3xwfFOSRPNB13f6zfaHl51LMS.W', 'PENDING', 'CUSTOMER', true, true), -- password: eo123
    (5, 'jovan.jovanovic@example.com', '$2a$12$MCb/cX7PwfhBOHufN9r4quU.lX3xwfFOSRPNB13f6zfaHl51LMS.W', 'ACTIVE', 'MANAGER', true, true), -- password: eo123
    (6, 'jovana2.jovanovic@example.com', '$2a$12$2BjbOilpwg2mJ4aowasUTuymYiolF6e5NXo.bImP58h2xcT77opvK', 'ACTIVE', 'CUSTOMER', true, true), -- password: p123
    (7, 'milan.milanovic@example.com', '$2a$12$2BjbOilpwg2mJ4aowasUTuymYiolF6e5NXo.bImP58h2xcT77opvK', 'ACTIVE', 'CUSTOMER', true, true), -- password: p123
    (8,  'sandra.sandric@example.com', '$2a$12$2BjbOilpwg2mJ4aowasUTuymYiolF6e5NXo.bImP58h2xcT77opvK', 'ACTIVE', 'MANAGER', true, true), -- password: p123
    (9,  'stefan.stefanovic@example.com', '$2a$12$MCb/cX7PwfhBOHufN9r4quU.lX3xwfFOSRPNB13f6zfaHl51LMS.W','PENDING', 'CUSTOMER', true, true); -- password: eo123


INSERT INTO persons (id, first_name, last_name, profile_image, account_id)
VALUES
    (3, 'Marko', 'Marković', 'https://example.com/profiles/marko.jpg', 3),
    (4, 'Ana', 'Anić', 'https://example.com/profiles/ana.jpg', 4),
    (5, 'Jovan', 'Jovanovic', 'https://example.com/profiles/jovan.jpg', 5),
    (6, 'Jovana', 'Jovanović', 'https://example.com/profiles/jovana.jpg', 6),
    (7, 'Milan', 'Milanović',  'https://example.com/profiles/milan.jpg', 7),
    (8, 'Sandra', 'Sandrić',  'https://example.com/profiles/sandra.jpg', 8),
    (9, 'Stefan', 'Stefanović',  'https://example.com/profiles/stefan.jpg', 9);

INSERT INTO app_user (id)
SELECT p.id
FROM persons p
JOIN user_accounts ua ON ua.id = p.account_id
LEFT JOIN managers a            ON a.id = p.id
LEFT JOIN customers b            ON b.id = p.id
LEFT JOIN app_user au        ON au.id = p.id
WHERE ua.role = 'USER'
  AND a.id IS NULL AND b.id IS NULL
  AND au.id IS NULL
ON CONFLICT (id) DO NOTHING;


INSERT INTO customers VALUES (3), (4), (6), (7), (9);
INSERT INTO managers(id) VALUES (5), (8);

---- =============================================
---- LOCATION
---- =============================================
--INSERT INTO locations (country, city, latitude, longitude) VALUES ('Srbija', 'Novi Sad', 45.2671, 19.8335);
--INSERT INTO locations (country, city, latitude, longitude) VALUES ('Srbija', 'Beograd', 44.7866, 20.4489);
--INSERT INTO locations (country, city, latitude, longitude) VALUES ('Nemačka', 'Wolfsburg', 52.4227, 10.7865);
--INSERT INTO locations (country, city, latitude, longitude) VALUES ('Nemačka', 'Berlin', 52.5200, 13.4050);
--INSERT INTO locations (country, city, latitude, longitude) VALUES ('Nemačka', 'Munich', 48.1351, 11.5820);
--INSERT INTO locations (country, city, latitude, longitude) VALUES ('Srbija', 'Subotica', 46.1005, 19.6639);
--INSERT INTO locations (country, city, latitude, longitude) VALUES ('Srbija', 'Niš', 43.3209, 21.8958);
--INSERT INTO locations (country, city, latitude, longitude) VALUES ('Srbija', 'Kragujevac', 44.0165, 20.9189); -- Fiat fabrika
--INSERT INTO locations (country, city, latitude, longitude) VALUES ('Mađarska', 'Budapest', 47.4979, 19.0402);
--INSERT INTO locations (country, city, latitude, longitude) VALUES ('Austrija', 'Vienna', 48.2082, 16.3738); -- Beč
--INSERT INTO locations (country, city, latitude, longitude) VALUES ('Austrija', 'Salzburg', 47.8095, 13.0550);
--INSERT INTO locations (country, city, latitude, longitude) VALUES ('Nemačka', 'Nuremberg', 49.4521, 11.0767);

-- =============================================
-- VOLKSWAGEN GROUP - VOZNI PARK
-- =============================================
-- =============================================
-- 1. PRVO UNOSIMO PROIZVOĐAČE (VehicleMake)
-- =============================================
--
--INSERT INTO vehicle_makes (name) VALUES ('Volkswagen');
--INSERT INTO vehicle_makes (name) VALUES ('Škoda');
--INSERT INTO vehicle_makes (name) VALUES ('MAN');
--INSERT INTO vehicle_makes (name) VALUES ('Scania');
--INSERT INTO vehicle_makes (name) VALUES ('Ducati');
--INSERT INTO vehicle_makes (name) VALUES ('Audi');
--INSERT INTO vehicle_makes (name) VALUES ('Porsche');
--INSERT INTO vehicle_makes (name) VALUES ('Lamborghini');
--INSERT INTO vehicle_makes (name) VALUES ('Bentley');
--INSERT INTO vehicle_makes (name) VALUES ('CUPRA');
--
---- =============================================
---- 2. ZATIM UNOSIMO MODELE (VehicleModel)
---- =============================================
--
---- 1. VOLKSWAGEN
--INSERT INTO vehicle_models (name, make_id) VALUES ('Caddy Cargo', (SELECT id FROM vehicle_makes WHERE name = 'Volkswagen'));
--INSERT INTO vehicle_models (name, make_id) VALUES ('Transporter 6.1', (SELECT id FROM vehicle_makes WHERE name = 'Volkswagen'));
--INSERT INTO vehicle_models (name, make_id) VALUES ('Crafter', (SELECT id FROM vehicle_makes WHERE name = 'Volkswagen'));
--INSERT INTO vehicle_models (name, make_id) VALUES ('Amarok', (SELECT id FROM vehicle_makes WHERE name = 'Volkswagen'));
--INSERT INTO vehicle_models (name, make_id) VALUES ('ID. Buzz Cargo', (SELECT id FROM vehicle_makes WHERE name = 'Volkswagen'));
--
---- 2. ŠKODA
--INSERT INTO vehicle_models (name, make_id) VALUES ('Praktik', (SELECT id FROM vehicle_makes WHERE name = 'Škoda'));
--INSERT INTO vehicle_models (name, make_id) VALUES ('Octavia Combi', (SELECT id FROM vehicle_makes WHERE name = 'Škoda'));
--
---- 3. MAN
--INSERT INTO vehicle_models (name, make_id) VALUES ('TGE', (SELECT id FROM vehicle_makes WHERE name = 'MAN'));
--INSERT INTO vehicle_models (name, make_id) VALUES ('TGL', (SELECT id FROM vehicle_makes WHERE name = 'MAN'));
--INSERT INTO vehicle_models (name, make_id) VALUES ('TGX', (SELECT id FROM vehicle_makes WHERE name = 'MAN'));
--
---- 4. SCANIA
--INSERT INTO vehicle_models (name, make_id) VALUES ('P-Series', (SELECT id FROM vehicle_makes WHERE name = 'Scania'));
--INSERT INTO vehicle_models (name, make_id) VALUES ('R-Series', (SELECT id FROM vehicle_makes WHERE name = 'Scania'));
--
---- 5. DUCATI
--INSERT INTO vehicle_models (name, make_id) VALUES ('Multistrada V4', (SELECT id FROM vehicle_makes WHERE name = 'Ducati'));
--
---- 6. AUDI
--INSERT INTO vehicle_models (name, make_id) VALUES ('Q7', (SELECT id FROM vehicle_makes WHERE name = 'Audi'));
--INSERT INTO vehicle_models (name, make_id) VALUES ('A6 Avant', (SELECT id FROM vehicle_makes WHERE name = 'Audi'));
--INSERT INTO vehicle_models (name, make_id) VALUES ('e-tron', (SELECT id FROM vehicle_makes WHERE name = 'Audi'));
--
---- 7. PORSCHE
--INSERT INTO vehicle_models (name, make_id) VALUES ('Cayenne', (SELECT id FROM vehicle_makes WHERE name = 'Porsche'));
--INSERT INTO vehicle_models (name, make_id) VALUES ('Macan', (SELECT id FROM vehicle_makes WHERE name = 'Porsche'));
--
---- 8. LAMBORGHINI & BENTLEY
--INSERT INTO vehicle_models (name, make_id) VALUES ('Urus', (SELECT id FROM vehicle_makes WHERE name = 'Lamborghini'));
--INSERT INTO vehicle_models (name, make_id) VALUES ('Bentayga', (SELECT id FROM vehicle_makes WHERE name = 'Bentley'));
--
---- 9. CUPRA
--INSERT INTO vehicle_models (name, make_id) VALUES ('Formentor', (SELECT id FROM vehicle_makes WHERE name = 'CUPRA'));


SELECT setval('user_accounts_id_seq', (SELECT MAX(id) FROM user_accounts));
--SELECT setval('customers_id_seq', (SELECT MAX(id) FROM customers));
--SELECT setval('managers_id_seq', (SELECT MAX(id) FROM managers));
SELECT setval('persons_id_seq', (SELECT MAX(id) FROM persons));

SELECT setval('vehicle_models_id_seq', (SELECT MAX(id) FROM vehicle_models));
SELECT setval('locations_id_seq', (SELECT MAX(id) FROM locations));
--
--
--INSERT INTO factories (name, location_id, address)
--VALUES ('Factory 1', 1, 'Adress 1');
--INSERT INTO products (name, description, image_url, price, weight, category, for_sale)
--VALUES ('Product A', 'Description A', 'https://example.com/images/productA.jpg',149.99,
--       2.0, 'CATEGORY_1', true);
--INSERT INTO product_factories (product_id, factory_id)
--VALUES (1, 1);
--
--INSERT INTO companies (
--    owner_id,
--    name,
--    address,
--    city,
--    country,
--    status,
--    rejection_reason,
--    created_at
--)
--VALUES (
--    7,
--    'Milan Logistics DOO',
--    'Industrijska 12',
--    'Novi Sad',
--    'Srbija',
--    'APPROVED',
--    NULL,
--    NOW()
--);
--
--INSERT INTO warehouses (
--    name,
--    address,
--    location_id,
--    is_online,
--    last_heartbeat)
--  VALUES
-- ('Central Warehouse Novi Sad', 'Industrijska Zona 45', 1, false, NULL),
-- ('Belgrade Distribution Center', 'Autoput 12', 2, false, NULL),
-- ('Subotica Distribution Center', 'Ulica starih zanata', 6, false, NULL);
--
--UPDATE warehouses
--SET version = 0
--WHERE version IS NULL;
--
--INSERT INTO warehouse_sectors
--(name, description, warehouse_id, last_temperature, last_measured_at)
--VALUES
--('Cold Storage','Temperature-controlled storage area for perishable or sensitive goods.', 3, NULL, NULL),
--('Dry Storage','General-purpose storage area for non-perishable products.',3,NULL,NULL),
--('Spare Parts', 'Storage area dedicated to vehicle spare parts and components.', 3, NULL, NULL),
--('Cold Storage - Ice', 'Temperature-controlled storage area for perishable or sensitive goods.', 2, NULL, NULL),
--('Spare Parts', 'Storage area dedicated to vehicle spare parts and components.', 2, NULL, NULL),
--('Heavy Goods', 'Storage area designed for large and heavy products requiring special handling.', 1, NULL, NULL),
--('Electronics Storage', 'Secure storage area for electronic equipment and sensitive components.', 1, NULL, NULL);

CREATE INDEX idx_warehouse_name
ON warehouses(name);

CREATE INDEX idx_location_country
ON locations(country);

CREATE INDEX idx_location_city
ON locations(city);
--
--INSERT INTO vehicles (current_latitude, current_longitude, is_online, max_weight, vehicle_status, id, last_heartbeat, model_id, version, license_plate, status_note)
--VALUES
--(44.7866, 20.4489, false, 1000, 0, 1, NULL, 13, 0, 'KSQ-DF-432', NULL),
--(44.7866, 20.4489, false, 1000, 0, 2, NULL, 9, 0, 'AVC-SS-213', NULL),
--(44.7866, 20.4489, false, 2000, 0, 4, NULL, 9, 0, 'SAD-SD-324', NULL), -- FIX: Dodate vrednosti koje su falile
--(44.7866, 20.4489, false, 234, 0, 5, NULL, 19, 0, 'EDO-DS-231', NULL),
--(44.7866, 20.4489, false, 324, 0, 6, NULL, 6, 0, 'WDW-ED-123', NULL),
--(44.7866, 20.4489, false, 531, 0, 7, NULL, 18, 0, 'EWD-FE-343', NULL),
--(44.7866, 20.4489, false, 313, 0, 8, NULL, 17, 0, 'FER-FR-344', NULL),
--(44.7866, 20.4489, false, 455, 0, 9, NULL, 8, 0, 'ERF-HH-453', NULL),
--(44.7866, 20.4489, false, 345, 0, 10, NULL, 19, 0, 'GRF-GD-545', NULL),
--(44.7866, 20.4489, false, 200, 0, 11, NULL, 13, 0, 'FGG-FR-435', NULL),
--(44.7866, 20.4489, false, 300, 0, 12, NULL, 15, 0, 'FDF-HY-657', NULL);
--

-- =============================================
-- 1. UNOS SVIH 16 KOMPANIJA (1 Milan + 15 novih)
-- =============================================
-- Obrisan je Milan od gore da bi sve bilo u jednom bloku radi preglednosti ID-eva
--DELETE FROM companies; -- Čistimo ako ima nečeg
--
--INSERT INTO companies (id, owner_id, name, address, city, country, status, rejection_reason, created_at, version)
--VALUES
--    (1, 6, 'Milan Logistics DOO', 'Industrijska 12', 'Novi Sad', 'Srbija', 'APPROVED', NULL, NOW(), 0),
--    (2, 6, 'Marko Trans d.o.o.', 'Bulevar Oslobođenja 45', 'Novi Sad', 'Srbija', 'APPROVED', NULL, '2026-02-20 10:00:00', 0),
--    (3, 6, 'Ana Express Delivery', 'Knez Mihailova 12', 'Beograd', 'Srbija', 'PENDING', NULL, '2026-02-25 14:30:00', 0),
--    (4, 6, 'Jovana Logistics Solutions', 'Šumadijska 2', 'Kragujevac', 'Srbija', 'APPROVED', NULL, '2026-02-28 09:15:00', 0),
--    (5, 6, 'Milan Junior Freight', 'Futoška 10', 'Novi Sad', 'Srbija', 'DECLINED', 'Invalid tax documentation.', '2026-02-22 11:00:00', 0),
--    (6, 6, 'Stefanovic Cargo', 'Voždova 55', 'Niš', 'Srbija', 'APPROVED', NULL, '2026-03-01 08:00:00', 0),
--    (7, 6, 'Vojvodina Sped', 'Temerinska 101', 'Novi Sad', 'Srbija', 'PENDING', NULL, '2026-03-01 09:20:00', 0),
--    (8, 6, 'Belgrade Blue Carriers', 'Cvijićeva 8', 'Beograd', 'Srbija', 'APPROVED', NULL, '2026-02-15 16:45:00', 0),
--    (9, 6, 'EuroConnect GmbH', 'Berliner Str. 15', 'Berlin', 'Nemačka', 'APPROVED', NULL, '2026-02-10 12:00:00', 0),
--    (10, 6, 'Alps Transport', 'Mozartplatz 1', 'Salzburg', 'Austrija', 'PENDING', NULL, '2026-03-01 11:30:00', 0),
--    (11, 6, 'Balkan Road Warriors', 'Subotička 4', 'Subotica', 'Srbija', 'APPROVED', NULL, '2026-02-18 13:10:00', 0),
--    (12, 6, 'Danube Shipping Co.', 'Dunavska 1', 'Novi Sad', 'Srbija', 'APPROVED', NULL, '2026-02-14 10:00:00', 0),
--    (13, 6, 'Central Balkan Trans', 'Kragujevačkog oktobra 3', 'Kragujevac', 'Srbija', 'DECLINED', 'Name already exists.', '2026-02-19 15:00:00', 0),
--    (14, 6, 'Wolfsburg Parts Logistics', 'Porschestraße 22', 'Wolfsburg', 'Nemačka', 'APPROVED', NULL, '2026-02-27 17:00:00', 0),
--    (15, 6, 'Vienna Express', 'Stephansplatz 5', 'Vienna', 'Austrija', 'PENDING', NULL, '2026-03-01 12:00:00', 0),
--    (16, 6, 'Pannonian Freight', 'Andrassy ut 10', 'Budapest', 'Mađarska', 'APPROVED', NULL, '2026-02-24 09:00:00', 0);
--
---- =============================================
---- 2. OPERATIVNE LOKACIJE (Junction Table)
---- =============================================
--INSERT INTO company_operating_locations (company_id, location_id)
--VALUES
--    (1, 1), (1, 2),         -- Milan (ID 1)
--    (2, 1), (2, 2), (2, 6), -- Marko
--    (3, 2), (3, 7),         -- Ana
--    (4, 8), (4, 1),         -- Jovana
--    (5, 1), (5, 2),         -- Milan Jr
--    (6, 7), (6, 12),        -- Stefanovic
--    (7, 1), (7, 6),         -- Vojvodina Sped
--    (8, 2), (8, 9),         -- Belgrade Blue
--    (9, 4), (9, 3), (9, 5), -- EuroConnect
--    (10, 11), (10, 10),     -- Alps
--    (11, 6), (11, 9),       -- Balkan Road
--    (12, 1), (12, 10),      -- Danube
--    (13, 8), (13, 2),       -- Central Balkan
--    (14, 3), (14, 4),       -- Wolfsburg
--    (15, 10), (15, 11),     -- Vienna Express
--    (16, 9), (16, 6);       -- Pannonian
--
---- =============================================
---- 3. SLIKE
---- =============================================
--INSERT INTO company_pictures (company_id, picture_path)
--VALUES
--    (1, 'logistics_main.jpg'), (2, 'trucks1.jpg'), (4, 'office.jpg'), (8, 'blue_truck.jpg');

-- OBAVEZNO RESETUJ SEKVENCU NA KRAJU
SELECT setval('companies_id_seq', (SELECT MAX(id) FROM companies));
-- -- =============================================
-- -- FACTORIES
-- -- =============================================
-- INSERT INTO factories (name, location_id, address)
-- VALUES
--     ('Fabrika1', 1, 'Adresa 1'),
--     ('Fabrika2', 2, 'Adresa 2'),
--     ('Fabrika3', 3, 'Adresa 3'),
--     ('Fabrika4', 4, 'Adresa 4'),
--     ('Fabrika5', 1, 'Adresa 1'),
--     ('Fabrika6', 2, 'Adresa 2'),
--     ('Fabrika7', 3, 'Adresa 3'),
--     ('Fabrika8', 4, 'Adresa 4'),
--     ('Fabrika9', 1, 'Adresa 1'),
--     ('Fabrika10', 2, 'Adresa 2'),
--     ('Fabrika11', 3, 'Adresa 3'),
--     ('Fabrika12', 4, 'Adresa 4'),
--     ('Fabrika13', 1, 'Adresa 1'),
--     ('Fabrika14', 2, 'Adresa 2'),
--     ('Fabrika15', 3, 'Adresa 3'),
--     ('Fabrika16', 4, 'Adresa 4'),
--     ('Fabrika17', 1, 'Adresa 1'),
--     ('Fabrika18', 2, 'Adresa 2'),
--     ('Fabrika19', 3, 'Adresa 3'),
--     ('Fabrika20', 4, 'Adresa 4');
--
--
--
-- -- ==============================================
-- -- PRODUCTS
-- -- ==============================================
-- INSERT INTO products (name, description, image_url, price, weight, category, for_sale)
-- VALUES
--     ('Product A', 'Description A', 'https://example.com/images/productA.jpg',149.99,
--         2.0, 'CATEGORY_1', true),
--     ('Product B', 'Description B', 'https://example.com/images/productB.jpg',139.99,
--         2.0, 'CATEGORY_2', false),
--     ('Product C', 'Description C', 'https://example.com/images/productC.jpg',129.99,
--      2.0, 'CATEGORY_1', true),
--     ('Product D', 'Description D', 'https://example.com/images/productD.jpg',119.99,
--      2.0, 'CATEGORY_2', false),
--     ('Product E', 'Description E', 'https://example.com/images/productE.jpg',109.99,
--      2.0, 'CATEGORY_1', false),
--     ('Product A2', 'Description A', 'https://example.com/images/productA.jpg',149.99,
--         2.0, 'CATEGORY_1', true),
--     ('Product B2', 'Description B', 'https://example.com/images/productB.jpg',139.99,
--         2.0, 'CATEGORY_2', false),
--     ('Product C2', 'Description C', 'https://example.com/images/productC.jpg',129.99,
--      2.0, 'CATEGORY_1', true),
--     ('Product D2', 'Description D', 'https://example.com/images/productD.jpg',119.99,
--      2.0, 'CATEGORY_2', false),
--     ('Product E2', 'Description E', 'https://example.com/images/productE.jpg',109.99,
--      2.0, 'CATEGORY_1', false),
--     ('Product A3', 'Description A', 'https://example.com/images/productA.jpg',149.99,
--      2.0, 'CATEGORY_1', true),
--     ('Product B3', 'Description B', 'https://example.com/images/productB.jpg',139.99,
--      2.0, 'CATEGORY_2', false),
--     ('Product C3', 'Description C', 'https://example.com/images/productC.jpg',129.99,
--      2.0, 'CATEGORY_1', true),
--     ('Product D3', 'Description D', 'https://example.com/images/productD.jpg',119.99,
--      2.0, 'CATEGORY_2', false),
--     ('Product E3', 'Description E', 'https://example.com/images/productE.jpg',109.99,
--      2.0, 'CATEGORY_1', false),
--     ('Product A4', 'Description A', 'https://example.com/images/productA.jpg',149.99,
--      2.0, 'CATEGORY_1', true),
--     ('Product B4', 'Description B', 'https://example.com/images/productB.jpg',139.99,
--      2.0, 'CATEGORY_2', false),
--     ('Product C4', 'Description C', 'https://example.com/images/productC.jpg',129.99,
--      2.0, 'CATEGORY_1', true),
--     ('Product D4', 'Description D', 'https://example.com/images/productD.jpg',119.99,
--      2.0, 'CATEGORY_2', false),
--     ('Product E4', 'Description E', 'https://example.com/images/productE.jpg',109.99,
--      2.0, 'CATEGORY_1', false),
--     ('Product A5', 'Description A', 'https://example.com/images/productA.jpg',149.99,
--      2.0, 'CATEGORY_1', true),
--     ('Product B5', 'Description B', 'https://example.com/images/productB.jpg',139.99,
--      2.0, 'CATEGORY_2', false),
--     ('Product C5', 'Description C', 'https://example.com/images/productC.jpg',129.99,
--      2.0, 'CATEGORY_1', true),
--     ('Product D5', 'Description D', 'https://example.com/images/productD.jpg',119.99,
--      2.0, 'CATEGORY_2', false),
--     ('Product E5', 'Description E', 'https://example.com/images/productE.jpg',109.99,
--      2.0, 'CATEGORY_1', false);
--
--
-- -- ==============================================
-- -- PRODUCTS_FACTORIES
-- -- ==============================================
-- INSERT INTO product_factories (product_id, factory_id)
-- VALUES
--     (1, 1),
--     (1, 2),
--     (2, 3),
--     (2, 4),
--     (3, 2),
--     (4, 3),
--     (5, 1);