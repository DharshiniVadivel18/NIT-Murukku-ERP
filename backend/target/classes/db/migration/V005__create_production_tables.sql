-- =============================================================
-- V005 : Production Runs, Consumption, Variance
-- =============================================================

-- ── Production Runs ───────────────────────────────────────────
CREATE TABLE production_runs (
    id               BIGSERIAL       PRIMARY KEY,
    bom_id           BIGINT          NOT NULL REFERENCES boms(id),
    run_date         DATE            NOT NULL,
    planned_batches  INT             NOT NULL DEFAULT 1 CHECK (planned_batches > 0),
    -- planned_output = bom.expected_output * planned_batches
    planned_output   NUMERIC(14,3)   NOT NULL,
    -- filled when run is completed
    good_output      NUMERIC(14,3)   CHECK (good_output >= 0),
    damaged_output   NUMERIC(14,3)   NOT NULL DEFAULT 0 CHECK (damaged_output >= 0),
    -- yield_pct = good_output / planned_output * 100 (computed by service, stored for reporting)
    yield_pct        NUMERIC(7,4),
    status           VARCHAR(20)     NOT NULL DEFAULT 'PLANNED'
                                     CHECK (status IN ('PLANNED','IN_PROGRESS','COMPLETED','CANCELLED')),
    created_by       BIGINT          REFERENCES users(id),
    created_at       TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

CREATE TRIGGER trg_production_runs_updated_at
    BEFORE UPDATE ON production_runs
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- ── Production Consumption (actual vs standard) ───────────────
CREATE TABLE production_consumption (
    id            BIGSERIAL       PRIMARY KEY,
    run_id        BIGINT          NOT NULL REFERENCES production_runs(id),
    item_type     VARCHAR(15)     NOT NULL CHECK (item_type IN ('RAW_MATERIAL','PACKAGING')),
    item_id       BIGINT          NOT NULL,
    unit_id       BIGINT          NOT NULL REFERENCES units(id),
    standard_qty  NUMERIC(14,3)   NOT NULL,
    actual_qty    NUMERIC(14,3)   NOT NULL CHECK (actual_qty >= 0),
    -- variance_qty = actual - standard (positive = over-consumed)
    variance_qty  NUMERIC(14,3)   GENERATED ALWAYS AS (actual_qty - standard_qty) STORED,
    -- variance_pct = (actual - standard) / standard * 100  — stored by service
    variance_pct  NUMERIC(7,4),
    -- flagged when ABS(variance_pct) > configured threshold (default 3%)
    is_flagged    BOOLEAN         NOT NULL DEFAULT FALSE,
    UNIQUE (run_id, item_type, item_id)
);
