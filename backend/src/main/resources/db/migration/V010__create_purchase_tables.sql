-- =============================================================
-- V010 : Purchasing
--        suppliers, purchase orders, purchase items, receipts
-- =============================================================

CREATE TABLE purchases (
    id               BIGSERIAL       PRIMARY KEY,
    supplier_id      BIGINT          NOT NULL REFERENCES suppliers(id),
    purchase_date    DATE            NOT NULL,
    reference_number VARCHAR(100),   -- supplier's invoice / bill number
    status           VARCHAR(15)     NOT NULL DEFAULT 'DRAFT'
                                     CHECK (status IN ('DRAFT','RECEIVED','CANCELLED')),
    total_amount     NUMERIC(14,2)   NOT NULL DEFAULT 0 CHECK (total_amount >= 0),
    created_by       BIGINT          REFERENCES users(id),
    created_at       TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

CREATE TABLE purchase_items (
    id           BIGSERIAL       PRIMARY KEY,
    purchase_id  BIGINT          NOT NULL REFERENCES purchases(id) ON DELETE CASCADE,
    item_type    VARCHAR(15)     NOT NULL CHECK (item_type IN ('RAW_MATERIAL','PACKAGING')),
    item_id      BIGINT          NOT NULL,   -- references raw_materials
    unit_id      BIGINT          NOT NULL REFERENCES units(id),
    quantity     NUMERIC(14,3)   NOT NULL CHECK (quantity > 0),
    unit_rate    NUMERIC(14,4)   NOT NULL CHECK (unit_rate >= 0),
    -- amount = quantity * unit_rate (rounded HALF_UP to 2dp)
    amount       NUMERIC(14,2)   NOT NULL CHECK (amount >= 0)
);

-- When a purchase is marked RECEIVED, PurchaseService posts
-- inventory_transactions rows (PURCHASE_RECEIPT) for each line item.
-- This is enforced in the service layer, not here.
