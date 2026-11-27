-- =============================================================
-- V006 : Sales Orders
-- =============================================================

CREATE TABLE sales_orders (
    id                BIGSERIAL     PRIMARY KEY,
    customer_id       BIGINT        NOT NULL REFERENCES customers(id),
    salesman_id       BIGINT        NOT NULL REFERENCES users(id),
    order_date        DATE          NOT NULL DEFAULT CURRENT_DATE,
    -- Status FSM:
    -- DRAFT → SUBMITTED → APPROVED / REJECTED
    -- APPROVED → INVOICED → DISPATCHED
    -- APPROVED → PARTIALLY_FULFILLED → BACKORDER (explicit workflow only)
    status            VARCHAR(25)   NOT NULL DEFAULT 'DRAFT'
                                    CHECK (status IN (
                                        'DRAFT','SUBMITTED','APPROVED','REJECTED',
                                        'INVOICED','DISPATCHED',
                                        'PARTIALLY_FULFILLED','BACKORDER'
                                    )),
    rejection_reason  TEXT,
    approved_by       BIGINT        REFERENCES users(id),
    approved_at       TIMESTAMPTZ,
    -- Idempotency key to prevent duplicate order submissions
    idempotency_key   VARCHAR(100)  UNIQUE,
    created_at        TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    created_by        BIGINT        REFERENCES users(id)
);

CREATE TRIGGER trg_sales_orders_updated_at
    BEFORE UPDATE ON sales_orders
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE TABLE sales_order_items (
    id               BIGSERIAL       PRIMARY KEY,
    order_id         BIGINT          NOT NULL REFERENCES sales_orders(id),
    product_id       BIGINT          NOT NULL REFERENCES products(id),
    ordered_qty      NUMERIC(14,3)   NOT NULL CHECK (ordered_qty > 0),
    -- approved_qty may differ from ordered_qty (admin can edit before approval)
    approved_qty     NUMERIC(14,3)   CHECK (approved_qty >= 0),
    unit_price       NUMERIC(14,2)   NOT NULL CHECK (unit_price >= 0),
    unit_id          BIGINT          NOT NULL REFERENCES units(id),
    -- NULL = fully fulfilled; PARTIAL = partial shortage; BACKORDER = full backorder
    shortage_status  VARCHAR(10)     CHECK (shortage_status IN ('PARTIAL','BACKORDER'))
);
