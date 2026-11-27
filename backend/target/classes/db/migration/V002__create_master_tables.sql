-- =============================================================
-- V002 : Master Data Tables
--        units, unit_conversions, product_categories, products,
--        product_prices, customers, salesman_customers,
--        customer_prices, suppliers, raw_materials
-- =============================================================

-- ── Units of measure ──────────────────────────────────────────
CREATE TABLE units (
    id     BIGSERIAL    PRIMARY KEY,
    name   VARCHAR(50)  NOT NULL UNIQUE,
    symbol VARCHAR(20)  NOT NULL UNIQUE,
    -- WEIGHT | VOLUME | COUNT (COUNT units are non-convertible unless explicit conversion exists)
    type   VARCHAR(10)  NOT NULL CHECK (type IN ('WEIGHT','VOLUME','COUNT'))
);

-- ── Unit Conversions (bidirectional rows) ─────────────────────
-- factor: 1 from_unit = factor to_unit  (e.g. 1 kg = 1000 g → factor = 1000)
CREATE TABLE unit_conversions (
    id           BIGSERIAL      PRIMARY KEY,
    from_unit_id BIGINT         NOT NULL REFERENCES units(id),
    to_unit_id   BIGINT         NOT NULL REFERENCES units(id),
    factor       NUMERIC(18,8)  NOT NULL CHECK (factor > 0),
    UNIQUE (from_unit_id, to_unit_id),
    CHECK (from_unit_id <> to_unit_id)
);

-- ── Product Categories ────────────────────────────────────────
CREATE TABLE product_categories (
    id          BIGSERIAL    PRIMARY KEY,
    name        VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255)
);

-- ── Products (Finished Goods) ─────────────────────────────────
CREATE TABLE products (
    id                     BIGSERIAL      PRIMARY KEY,
    category_id            BIGINT         NOT NULL REFERENCES product_categories(id),
    unit_id                BIGINT         NOT NULL REFERENCES units(id),   -- selling unit
    sku                    VARCHAR(50)    NOT NULL UNIQUE,
    name                   VARCHAR(200)   NOT NULL,
    hsn_code               VARCHAR(20)    NOT NULL,
    gst_rate               NUMERIC(5,2)   NOT NULL CHECK (gst_rate >= 0 AND gst_rate <= 100),
    standard_selling_price NUMERIC(14,2)  NOT NULL CHECK (standard_selling_price >= 0),
    active                 BOOLEAN        NOT NULL DEFAULT TRUE,
    created_at             TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at             TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    created_by             BIGINT         REFERENCES users(id)
);

CREATE TRIGGER trg_products_updated_at
    BEFORE UPDATE ON products
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- ── Product Price History ─────────────────────────────────────
CREATE TABLE product_prices (
    id             BIGSERIAL      PRIMARY KEY,
    product_id     BIGINT         NOT NULL REFERENCES products(id),
    price          NUMERIC(14,2)  NOT NULL CHECK (price >= 0),
    effective_from DATE           NOT NULL,
    effective_to   DATE,
    created_by     BIGINT         REFERENCES users(id),
    created_at     TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    CHECK (effective_to IS NULL OR effective_to > effective_from)
);

-- ── Customers / Distributors / Retailers ─────────────────────
CREATE TABLE customers (
    id         BIGSERIAL     PRIMARY KEY,
    name       VARCHAR(200)  NOT NULL,
    gstin      VARCHAR(20),
    -- GST state code: 33 = Tamil Nadu, 29 = Karnataka, etc.
    state_code VARCHAR(5)    NOT NULL,
    address    TEXT,
    phone      VARCHAR(20),
    email      VARCHAR(100),
    active     BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    created_by BIGINT        REFERENCES users(id)
);

CREATE TRIGGER trg_customers_updated_at
    BEFORE UPDATE ON customers
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- ── Salesman ↔ Customer Assignment ───────────────────────────
CREATE TABLE salesman_customers (
    salesman_id     BIGINT  NOT NULL REFERENCES users(id),
    customer_id     BIGINT  NOT NULL REFERENCES customers(id),
    assigned_from   DATE    NOT NULL DEFAULT CURRENT_DATE,
    assigned_to     DATE,
    PRIMARY KEY (salesman_id, customer_id),
    CHECK (assigned_to IS NULL OR assigned_to > assigned_from)
);

-- ── Customer-Specific Pricing ─────────────────────────────────
CREATE TABLE customer_prices (
    id             BIGSERIAL      PRIMARY KEY,
    customer_id    BIGINT         NOT NULL REFERENCES customers(id),
    product_id     BIGINT         NOT NULL REFERENCES products(id),
    price          NUMERIC(14,2)  NOT NULL CHECK (price >= 0),
    effective_from DATE           NOT NULL,
    effective_to   DATE,
    UNIQUE (customer_id, product_id, effective_from),
    CHECK (effective_to IS NULL OR effective_to > effective_from)
);

-- ── Suppliers ─────────────────────────────────────────────────
CREATE TABLE suppliers (
    id         BIGSERIAL     PRIMARY KEY,
    name       VARCHAR(200)  NOT NULL,
    gstin      VARCHAR(20),
    state_code VARCHAR(5),
    address    TEXT,
    phone      VARCHAR(20),
    active     BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

-- ── Raw Materials (also used for packaging: item_type flag) ───
-- Packaging (Pouches, Cartons) are raw_materials with type='PACKAGING'
CREATE TABLE raw_materials (
    id             BIGSERIAL      PRIMARY KEY,
    name           VARCHAR(200)   NOT NULL,
    sku            VARCHAR(50)    NOT NULL UNIQUE,
    unit_id        BIGINT         NOT NULL REFERENCES units(id),
    material_type  VARCHAR(15)    NOT NULL DEFAULT 'RAW' CHECK (material_type IN ('RAW','PACKAGING')),
    reorder_level  NUMERIC(14,3)  CHECK (reorder_level >= 0),
    standard_cost  NUMERIC(14,4)  NOT NULL DEFAULT 0 CHECK (standard_cost >= 0),
    active         BOOLEAN        NOT NULL DEFAULT TRUE,
    created_at     TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);
