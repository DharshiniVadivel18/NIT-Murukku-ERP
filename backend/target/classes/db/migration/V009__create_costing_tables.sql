-- =============================================================
-- V009 : Costing Tables
--        production_costs (per run), cost_settings (config)
-- =============================================================

CREATE TABLE production_costs (
    id                      BIGSERIAL       PRIMARY KEY,
    run_id                  BIGINT          NOT NULL UNIQUE REFERENCES production_runs(id),
    -- Component costs (all BigDecimal, NUMERIC)
    raw_material_cost       NUMERIC(14,2)   NOT NULL DEFAULT 0 CHECK (raw_material_cost >= 0),
    packaging_cost          NUMERIC(14,2)   NOT NULL DEFAULT 0 CHECK (packaging_cost >= 0),
    labour_cost             NUMERIC(14,2)   NOT NULL DEFAULT 0 CHECK (labour_cost >= 0),
    energy_cost             NUMERIC(14,2)   NOT NULL DEFAULT 0 CHECK (energy_cost >= 0),
    -- total_cost = sum of all four components
    total_cost              NUMERIC(14,2)   NOT NULL DEFAULT 0,
    good_output             NUMERIC(14,3)   NOT NULL,
    -- cost_per_good_packet = total_cost / good_output  (HALF_UP, 4dp)
    cost_per_good_packet    NUMERIC(14,4),
    selling_price_per_packet NUMERIC(14,2),
    profit_per_packet       NUMERIC(14,4),
    -- margin_pct = profit_per_packet / selling_price * 100
    margin_pct              NUMERIC(7,4),
    created_at              TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

-- ── Configurable Cost Settings ───────────────────────────────
-- Keys and their meaning:
--   VARIANCE_FLAG_THRESHOLD_PCT   default: 3    (flag variance above this %)
--   RM_OPENING_COST_FLOUR_PER_KG  default: 40   (₹/kg, for initial weighted-average)
--   RM_OPENING_COST_OIL_PER_L     default: 120  (₹/L)
--   RM_OPENING_COST_SPICE_PER_KG  default: 300  (₹/kg)
--   PKG_OPENING_COST_POUCH_EACH   default: 1.50 (₹ each)
--   PKG_OPENING_COST_CARTON_EACH  default: 25   (₹ each)
--   DEFAULT_SELLING_PRICE_PER_PKT default: 50   (₹)
CREATE TABLE cost_settings (
    id            BIGSERIAL    PRIMARY KEY,
    setting_key   VARCHAR(100) NOT NULL UNIQUE,
    setting_value VARCHAR(500) NOT NULL,
    description   TEXT,
    updated_by    BIGINT       REFERENCES users(id),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TRIGGER trg_cost_settings_updated_at
    BEFORE UPDATE ON cost_settings
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- ── Weighted-Average Cost View ────────────────────────────────
-- Computed by Java service using BigDecimal; this view is for reporting only.
-- Formula:  WAC = SUM(qty_in * cost_at_time) / SUM(qty_in)
-- The service maintains a running WAC per raw material.
