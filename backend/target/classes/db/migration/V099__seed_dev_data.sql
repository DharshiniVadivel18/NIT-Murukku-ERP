-- =============================================================
-- V099 : Dev Seed Data
--        • One user per role (password = Test@1234, BCrypt via pgcrypto)
--        • Units, raw materials, packaging, products
--        • Customers, suppliers, BOM v1
--        • Opening stock (benchmark initial state)
--        • Cost settings
--        • Invoice sequence for FY 2026-27
-- =============================================================
-- NOTE: This migration runs only in dev (SPRING_PROFILES_ACTIVE=dev).
--       In production, Flyway is configured to skip V099 by setting
--       flyway.target=V012 or by moving this file outside the scan path.
-- =============================================================

-- ── pgcrypto must exist (created in V001) ────────────────────
-- Passwords: all seed users → 'Test@1234'
-- BCrypt(10) generated here via pgcrypto; Spring Security uses $2a$ format = compatible.

-- ══════════════════════════════════════════════════════════════
--  1. ROLES
-- ══════════════════════════════════════════════════════════════
INSERT INTO roles (name, description) VALUES
    ('ROLE_OWNER',                   'Business owner: full read access + dashboards'),
    ('ROLE_FACTORY_ADMIN',           'Order approval, invoicing, dispatch, payments, inventory reports'),
    ('ROLE_SALESMAN',                'Create orders for assigned customers only'),
    ('ROLE_PRODUCTION_SUPERVISOR',   'Record production runs, consumption, variance'),
    ('ROLE_ACCOUNTANT',              'Read-only: all financial, GST, inventory, production reports + exports')
ON CONFLICT (name) DO NOTHING;

-- ══════════════════════════════════════════════════════════════
--  2. USERS  (password = 'Test@1234')
-- ══════════════════════════════════════════════════════════════
INSERT INTO users (username, email, password_hash, full_name, active) VALUES
    ('owner',          'owner@murukku.local',      crypt('Test@1234', gen_salt('bf', 10)), 'Rajan Subramaniam',    TRUE),
    ('factory_admin',  'admin@murukku.local',       crypt('Test@1234', gen_salt('bf', 10)), 'Meena Krishnamurthy',  TRUE),
    ('salesman_a',     'salesman_a@murukku.local',  crypt('Test@1234', gen_salt('bf', 10)), 'Arun Kumar',           TRUE),
    ('salesman_b',     'salesman_b@murukku.local',  crypt('Test@1234', gen_salt('bf', 10)), 'Bhaskar Rajan',        TRUE),
    ('supervisor',     'supervisor@murukku.local',  crypt('Test@1234', gen_salt('bf', 10)), 'Senthil Murugan',      TRUE),
    ('accountant',     'accountant@murukku.local',  crypt('Test@1234', gen_salt('bf', 10)), 'Kavitha Rao',          TRUE)
ON CONFLICT (username) DO NOTHING;

-- ── Assign roles ──────────────────────────────────────────────
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE (u.username = 'owner'         AND r.name = 'ROLE_OWNER')
   OR (u.username = 'factory_admin' AND r.name = 'ROLE_FACTORY_ADMIN')
   OR (u.username = 'salesman_a'    AND r.name = 'ROLE_SALESMAN')
   OR (u.username = 'salesman_b'    AND r.name = 'ROLE_SALESMAN')
   OR (u.username = 'supervisor'    AND r.name = 'ROLE_PRODUCTION_SUPERVISOR')
   OR (u.username = 'accountant'    AND r.name = 'ROLE_ACCOUNTANT')
ON CONFLICT DO NOTHING;

-- ══════════════════════════════════════════════════════════════
--  3. UNITS OF MEASURE
-- ══════════════════════════════════════════════════════════════
INSERT INTO units (name, symbol, type) VALUES
    ('Kilogram',  'kg',   'WEIGHT'),
    ('Gram',      'g',    'WEIGHT'),
    ('Litre',     'L',    'VOLUME'),
    ('Millilitre','mL',   'VOLUME'),
    ('Piece',     'pcs',  'COUNT'),   -- loose count (pouches, cartons, packets)
    ('Packet',    'pkt',  'COUNT'),   -- finished-good selling unit (Murukku 200g)
    ('Carton',    'ctn',  'COUNT')    -- outer carton (non-convertible without explicit rule)
ON CONFLICT (name) DO NOTHING;

-- ── Unit conversions (bidirectional) ─────────────────────────
INSERT INTO unit_conversions (from_unit_id, to_unit_id, factor)
SELECT f.id, t.id, fc.factor FROM (VALUES
    ('kg',  'g',   1000),
    ('g',   'kg',  0.001),
    ('L',   'mL',  1000),
    ('mL',  'L',   0.001)
) AS fc(from_sym, to_sym, factor)
JOIN units f ON f.symbol = fc.from_sym
JOIN units t ON t.symbol = fc.to_sym
ON CONFLICT (from_unit_id, to_unit_id) DO NOTHING;

-- ══════════════════════════════════════════════════════════════
--  4. SUPPLIERS
-- ══════════════════════════════════════════════════════════════
INSERT INTO suppliers (name, gstin, state_code, address, phone) VALUES
    ('Annamalai Flour Mills',     '33AABCA1234N1Z1', '33', 'Trichy, Tamil Nadu',   '0431-2000101'),
    ('Krishna Oils & Spices Co',  '33AABCK5678N1Z2', '33', 'Madurai, Tamil Nadu',  '0452-2000202'),
    ('Sri Murugan Packaging',     '33AABCS9999N1Z3', '33', 'Coimbatore, Tamil Nadu', '0422-2000303')
ON CONFLICT DO NOTHING;

-- ══════════════════════════════════════════════════════════════
--  5. PRODUCT CATEGORIES
-- ══════════════════════════════════════════════════════════════
INSERT INTO product_categories (name, description) VALUES
    ('Savoury Snacks', 'Deep-fried traditional South Indian snacks'),
    ('Sweets',         'Traditional Indian sweets and mithai'),
    ('Gift Packs',     'Assorted gift packaging')
ON CONFLICT (name) DO NOTHING;

-- ══════════════════════════════════════════════════════════════
--  6. RAW MATERIALS (type=RAW) + PACKAGING (type=PACKAGING)
-- ══════════════════════════════════════════════════════════════
-- standard_cost used as opening cost for weighted-average seeding (see A6)
INSERT INTO raw_materials (name, sku, unit_id, material_type, reorder_level, standard_cost) VALUES
    ('Rice Flour',      'RM-001', (SELECT id FROM units WHERE symbol='kg'),  'RAW',       20.000, 40.0000),
    ('Refined Oil',     'RM-002', (SELECT id FROM units WHERE symbol='L'),   'RAW',        5.000, 120.0000),
    ('Spice Mix',       'RM-003', (SELECT id FROM units WHERE symbol='kg'),  'RAW',        1.000, 300.0000),
    ('Murukku Pouches', 'PKG-001',(SELECT id FROM units WHERE symbol='pcs'), 'PACKAGING',  100,   1.5000),
    ('Outer Cartons',   'PKG-002',(SELECT id FROM units WHERE symbol='pcs'), 'PACKAGING',  5,     25.0000)
ON CONFLICT (sku) DO NOTHING;

-- ══════════════════════════════════════════════════════════════
--  7. PRODUCTS (Finished Goods)
-- ══════════════════════════════════════════════════════════════
-- HSN 1905: Bread, pastry, cakes, biscuits — includes murukku → GST 5%
INSERT INTO products (category_id, unit_id, sku, name, hsn_code, gst_rate, standard_selling_price,
                      active, created_by)
SELECT
    (SELECT id FROM product_categories WHERE name = 'Savoury Snacks'),
    (SELECT id FROM units WHERE symbol = 'pkt'),
    'FG-001',
    'Murukku 200g',
    '1905',
    5.00,
    50.00,  -- Assumption A1: ₹50/packet (see ASSUMPTIONS.md)
    TRUE,
    (SELECT id FROM users WHERE username = 'factory_admin')
ON CONFLICT (sku) DO NOTHING;

-- Product price history
INSERT INTO product_prices (product_id, price, effective_from, created_by)
SELECT
    (SELECT id FROM products WHERE sku = 'FG-001'),
    50.00,
    '2026-04-01',
    (SELECT id FROM users WHERE username = 'factory_admin')
ON CONFLICT DO NOTHING;

-- ══════════════════════════════════════════════════════════════
--  8. CUSTOMERS
-- ══════════════════════════════════════════════════════════════
-- state_code 33 = Tamil Nadu, 29 = Karnataka
-- Company is in Tamil Nadu (33); Retailer A = same state → CGST+SGST
--                                Distributor B = Karnataka → IGST
INSERT INTO customers (name, gstin, state_code, address, phone, active, created_by) VALUES
    ('Retailer A (Ravi Stores)',
     '33AABCR1111N1Z4', '33',
     'No. 5, Anna Salai, Chennai - 600002', '9444000001', TRUE,
     (SELECT id FROM users WHERE username = 'factory_admin')),
    ('Distributor B (Rao Enterprises)',
     '29AABCD2222N1Z5', '29',
     'MG Road, Bangalore - 560001', '9844000002', TRUE,
     (SELECT id FROM users WHERE username = 'factory_admin'))
ON CONFLICT DO NOTHING;

-- Realistic extra customers for dense seed data
INSERT INTO customers (name, gstin, state_code, address, phone, active, created_by) VALUES
    ('Chennai Supermart',     '33AABCC3333N1Z6', '33', 'T Nagar, Chennai',       '9444000003', TRUE, (SELECT id FROM users WHERE username = 'factory_admin')),
    ('Coimbatore Fresh Mart', '33AABCC4444N1Z7', '33', 'RS Puram, Coimbatore',   '0422-200004', TRUE,(SELECT id FROM users WHERE username = 'factory_admin')),
    ('Bangalore Grocers',     '29AABCB5555N1Z8', '29', 'Jayanagar, Bangalore',   '9844000005', TRUE, (SELECT id FROM users WHERE username = 'factory_admin')),
    ('Kerala Traders',        '32AABCK6666N1Z9', '32', 'Ernakulam, Kochi',       '9846000006', TRUE, (SELECT id FROM users WHERE username = 'factory_admin'))
ON CONFLICT DO NOTHING;

-- ── Salesman → Customer Assignments ──────────────────────────
-- Salesman A handles Retailer A + Chennai Supermart + Coimbatore Fresh Mart
-- Salesman B handles Distributor B + Bangalore Grocers + Kerala Traders
INSERT INTO salesman_customers (salesman_id, customer_id, assigned_from) VALUES
    ((SELECT id FROM users WHERE username='salesman_a'),
     (SELECT id FROM customers WHERE gstin='33AABCR1111N1Z4'), '2026-04-01'),
    ((SELECT id FROM users WHERE username='salesman_a'),
     (SELECT id FROM customers WHERE gstin='33AABCC3333N1Z6'), '2026-04-01'),
    ((SELECT id FROM users WHERE username='salesman_a'),
     (SELECT id FROM customers WHERE gstin='33AABCC4444N1Z7'), '2026-04-01'),
    ((SELECT id FROM users WHERE username='salesman_b'),
     (SELECT id FROM customers WHERE gstin='29AABCD2222N1Z5'), '2026-04-01'),
    ((SELECT id FROM users WHERE username='salesman_b'),
     (SELECT id FROM customers WHERE gstin='29AABCB5555N1Z8'), '2026-04-01'),
    ((SELECT id FROM users WHERE username='salesman_b'),
     (SELECT id FROM customers WHERE gstin='32AABCK6666N1Z9'), '2026-04-01')
ON CONFLICT DO NOTHING;

-- ══════════════════════════════════════════════════════════════
--  9. BOM Version 1 (Murukku 200g)
-- ══════════════════════════════════════════════════════════════
-- 1 batch → 200 packets expected output
-- Materials per batch: Flour 40kg, Oil 10L, Spice 1.2kg, Pouches 200, Cartons 10
INSERT INTO boms (product_id, version_number, batch_size, expected_output, output_unit_id, is_current, notes, created_by)
VALUES (
    (SELECT id FROM products WHERE sku = 'FG-001'),
    1,
    1,          -- batch_size = 1
    200.000,    -- 200 packets per batch
    (SELECT id FROM units WHERE symbol = 'pkt'),
    TRUE,
    'Standard recipe for Murukku 200g. Freeze this version; create v2 for any changes.',
    (SELECT id FROM users WHERE username = 'factory_admin')
) ON CONFLICT (product_id, version_number) DO NOTHING;

-- BOM Line Items
INSERT INTO bom_items (bom_id, item_type, item_id, unit_id, standard_qty)
SELECT
    (SELECT id FROM boms WHERE product_id = (SELECT id FROM products WHERE sku='FG-001') AND version_number=1),
    items.item_type,
    items.item_id,
    items.unit_id,
    items.standard_qty
FROM (VALUES
    ('RAW_MATERIAL', (SELECT id FROM raw_materials WHERE sku='RM-001'), (SELECT id FROM units WHERE symbol='kg'),  40.000),
    ('RAW_MATERIAL', (SELECT id FROM raw_materials WHERE sku='RM-002'), (SELECT id FROM units WHERE symbol='L'),   10.000),
    ('RAW_MATERIAL', (SELECT id FROM raw_materials WHERE sku='RM-003'), (SELECT id FROM units WHERE symbol='kg'),   1.200),
    ('PACKAGING',    (SELECT id FROM raw_materials WHERE sku='PKG-001'),(SELECT id FROM units WHERE symbol='pcs'), 200.000),
    ('PACKAGING',    (SELECT id FROM raw_materials WHERE sku='PKG-002'),(SELECT id FROM units WHERE symbol='pcs'),  10.000)
) AS items(item_type, item_id, unit_id, standard_qty)
ON CONFLICT DO NOTHING;

-- ══════════════════════════════════════════════════════════════
--  10. OPENING STOCK (Benchmark Initial State)
--      Flour 100 kg | Oil 30 L | Spice 5 kg
--      Pouches 500 pcs | Cartons 30 pcs | Murukku 200g 50 pkts
-- ══════════════════════════════════════════════════════════════
-- System user (created_by = NULL for opening entries — system-seeded)
-- txn_date = start of FY 2026-27
INSERT INTO inventory_transactions
    (item_type, item_id, unit_id, txn_type, quantity, source_doc_type, txn_date, notes)
VALUES
    -- Raw Materials
    ('RAW_MATERIAL',
     (SELECT id FROM raw_materials WHERE sku='RM-001'),
     (SELECT id FROM units WHERE symbol='kg'),
     'OPENING', 100.000, 'SEED', '2026-04-01', 'Opening stock: Rice Flour 100 kg'),

    ('RAW_MATERIAL',
     (SELECT id FROM raw_materials WHERE sku='RM-002'),
     (SELECT id FROM units WHERE symbol='L'),
     'OPENING', 30.000, 'SEED', '2026-04-01', 'Opening stock: Refined Oil 30 L'),

    ('RAW_MATERIAL',
     (SELECT id FROM raw_materials WHERE sku='RM-003'),
     (SELECT id FROM units WHERE symbol='kg'),
     'OPENING', 5.000, 'SEED', '2026-04-01', 'Opening stock: Spice Mix 5 kg'),

    -- Packaging
    ('PACKAGING',
     (SELECT id FROM raw_materials WHERE sku='PKG-001'),
     (SELECT id FROM units WHERE symbol='pcs'),
     'OPENING', 500.000, 'SEED', '2026-04-01', 'Opening stock: Murukku Pouches 500 pcs'),

    ('PACKAGING',
     (SELECT id FROM raw_materials WHERE sku='PKG-002'),
     (SELECT id FROM units WHERE symbol='pcs'),
     'OPENING', 30.000, 'SEED', '2026-04-01', 'Opening stock: Outer Cartons 30 pcs'),

    -- Finished Goods
    ('FINISHED_GOOD',
     (SELECT id FROM products WHERE sku='FG-001'),
     (SELECT id FROM units WHERE symbol='pkt'),
     'OPENING', 50.000, 'SEED', '2026-04-01', 'Opening stock: Murukku 200g 50 packets');

-- ══════════════════════════════════════════════════════════════
--  11. COST SETTINGS
-- ══════════════════════════════════════════════════════════════
INSERT INTO cost_settings (setting_key, setting_value, description) VALUES
    ('VARIANCE_FLAG_THRESHOLD_PCT',  '3',    'Flag production variance if ABS(variance%) > this value'),
    ('RM_OPENING_COST_RM001_PER_KG', '40',   'Opening WAC for Rice Flour (₹/kg) — used for initial weighted-average'),
    ('RM_OPENING_COST_RM002_PER_L',  '120',  'Opening WAC for Refined Oil (₹/L)'),
    ('RM_OPENING_COST_RM003_PER_KG', '300',  'Opening WAC for Spice Mix (₹/kg)'),
    ('PKG_OPENING_COST_PKG001_EACH', '1.50', 'Opening cost per Murukku Pouch (₹)'),
    ('PKG_OPENING_COST_PKG002_EACH', '25',   'Opening cost per Outer Carton (₹)'),
    ('DEFAULT_SELLING_PRICE_PER_PKT','50',   'Default selling price per packet (₹) — matches Murukku 200g standard price')
ON CONFLICT (setting_key) DO NOTHING;

-- ══════════════════════════════════════════════════════════════
--  12. INVOICE SEQUENCE (FY 2026-27)
-- ══════════════════════════════════════════════════════════════
-- financial_year=2026 means "FY 2026-27" (April 2026 – March 2027)
INSERT INTO invoice_sequences (financial_year, last_number)
VALUES (2026, 0)
ON CONFLICT (financial_year) DO NOTHING;

-- ══════════════════════════════════════════════════════════════
--  13. REALISTIC SEED ORDERS (for UI screenshots / dense data)
--      These are historical completed orders; the benchmark
--      scenario orders are created through application flows.
-- ══════════════════════════════════════════════════════════════
-- (Skipped here — historical orders are inserted by the
--  DataSeeder Spring component on startup in dev profile,
--  which uses the full service layer and business logic.)

-- ════════════════════════════════════════════════════════════
-- VERIFICATION QUERIES (comment out before running in CI)
-- ════════════════════════════════════════════════════════════
-- SELECT u.username, r.name AS role FROM users u JOIN user_roles ur ON ur.user_id=u.id JOIN roles r ON r.id=ur.role_id;
-- SELECT item_type, item_id, SUM(quantity) AS balance FROM inventory_transactions GROUP BY 1,2;
-- SELECT * FROM bom_items ORDER BY bom_id, item_type;
-- SELECT * FROM cost_settings;
