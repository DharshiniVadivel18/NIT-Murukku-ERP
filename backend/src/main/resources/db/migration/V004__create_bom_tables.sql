-- =============================================================
-- V004 : Bill of Materials (versioned)
-- =============================================================

-- ── BOM Header ────────────────────────────────────────────────
CREATE TABLE boms (
    id              BIGSERIAL       PRIMARY KEY,
    product_id      BIGINT          NOT NULL REFERENCES products(id),
    version_number  INT             NOT NULL DEFAULT 1 CHECK (version_number > 0),
    -- batch_size: number of batches this BOM describes (usually 1)
    batch_size      INT             NOT NULL DEFAULT 1 CHECK (batch_size > 0),
    -- expected_output: good packets per batch
    expected_output NUMERIC(14,3)   NOT NULL CHECK (expected_output > 0),
    output_unit_id  BIGINT          NOT NULL REFERENCES units(id),
    -- Only one version can be current per product at a time
    is_current      BOOLEAN         NOT NULL DEFAULT TRUE,
    notes           TEXT,
    created_by      BIGINT          REFERENCES users(id),
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    UNIQUE (product_id, version_number)
);

-- Ensure at most one current BOM per product
CREATE UNIQUE INDEX idx_boms_one_current
    ON boms (product_id)
    WHERE is_current = TRUE;

-- ── BOM Line Items ────────────────────────────────────────────
CREATE TABLE bom_items (
    id            BIGSERIAL       PRIMARY KEY,
    bom_id        BIGINT          NOT NULL REFERENCES boms(id) ON DELETE CASCADE,
    -- RAW_MATERIAL → item_id references raw_materials
    -- PACKAGING    → item_id references raw_materials (material_type='PACKAGING')
    item_type     VARCHAR(15)     NOT NULL CHECK (item_type IN ('RAW_MATERIAL','PACKAGING')),
    item_id       BIGINT          NOT NULL,
    unit_id       BIGINT          NOT NULL REFERENCES units(id),
    -- standard_qty: required per batch
    standard_qty  NUMERIC(14,3)   NOT NULL CHECK (standard_qty > 0)
);
