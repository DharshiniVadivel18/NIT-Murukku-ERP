-- =============================================================
-- V003 : Inventory — Append-Only Ledger
--        inventory_transactions only; balances are ALWAYS
--        derived via SUM(quantity) grouped by item.
--        No UPDATE or DELETE is permitted (enforced by trigger).
-- =============================================================

CREATE TABLE inventory_transactions (
    id              BIGSERIAL       PRIMARY KEY,
    -- RAW_MATERIAL | PACKAGING | FINISHED_GOOD
    item_type       VARCHAR(20)     NOT NULL CHECK (item_type IN ('RAW_MATERIAL','PACKAGING','FINISHED_GOOD')),
    item_id         BIGINT          NOT NULL,   -- FK to raw_materials (RAW/PKG) or products (FG)
    unit_id         BIGINT          NOT NULL REFERENCES units(id),
    -- Transaction types:
    --   OPENING            – initial stock seeding
    --   PURCHASE_RECEIPT   – raw material / packaging received from supplier
    --   PRODUCTION_INPUT   – consumed in a production run (negative)
    --   PRODUCTION_OUTPUT  – finished goods produced (positive)
    --   SALES_DISPATCH     – FG dispatched on an invoice (negative)
    --   ADJUSTMENT_IN      – manual positive correction
    --   ADJUSTMENT_OUT     – manual negative correction
    --   RETURN_FROM_CUSTOMER – returned FG (positive)
    --   DAMAGED_WRITE_OFF  – write-off of damaged goods (negative)
    txn_type        VARCHAR(30)     NOT NULL CHECK (txn_type IN (
        'OPENING',
        'PURCHASE_RECEIPT',
        'PRODUCTION_INPUT',
        'PRODUCTION_OUTPUT',
        'SALES_DISPATCH',
        'ADJUSTMENT_IN',
        'ADJUSTMENT_OUT',
        'RETURN_FROM_CUSTOMER',
        'DAMAGED_WRITE_OFF'
    )),
    -- positive = stock in, negative = stock out
    quantity        NUMERIC(14,3)   NOT NULL,
    source_doc_type VARCHAR(50),    -- e.g., 'PURCHASE', 'PRODUCTION_RUN', 'INVOICE'
    source_doc_id   BIGINT,
    txn_date        DATE            NOT NULL,
    notes           TEXT,
    created_by      BIGINT          REFERENCES users(id),
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

-- ── Immutability Trigger ──────────────────────────────────────
-- Corrections are made via reversing entries (ADJUSTMENT_IN / ADJUSTMENT_OUT),
-- never by modifying existing rows.
CREATE OR REPLACE FUNCTION prevent_inventory_mutation()
RETURNS TRIGGER AS $$
BEGIN
    RAISE EXCEPTION
        'inventory_transactions is an append-only ledger. '
        'Create a reversing entry instead of updating or deleting row id=%.', OLD.id
        USING ERRCODE = 'integrity_constraint_violation';
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_inventory_no_update
    BEFORE UPDATE ON inventory_transactions
    FOR EACH ROW EXECUTE FUNCTION prevent_inventory_mutation();

CREATE TRIGGER trg_inventory_no_delete
    BEFORE DELETE ON inventory_transactions
    FOR EACH ROW EXECUTE FUNCTION prevent_inventory_mutation();

-- ── Convenience View: Current Stock Balances ──────────────────
-- Uses SUM so it always reflects the full ledger.
CREATE OR REPLACE VIEW v_stock_balance AS
SELECT
    item_type,
    item_id,
    unit_id,
    SUM(quantity)                AS balance,
    MAX(txn_date)                AS last_movement_date,
    COUNT(*)                     AS total_entries
FROM inventory_transactions
GROUP BY item_type, item_id, unit_id;
