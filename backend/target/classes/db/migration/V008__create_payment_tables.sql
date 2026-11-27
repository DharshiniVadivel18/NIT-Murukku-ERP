-- =============================================================
-- V008 : Payments and Allocation
-- =============================================================

CREATE TABLE payments (
    id               BIGSERIAL       PRIMARY KEY,
    customer_id      BIGINT          NOT NULL REFERENCES customers(id),
    payment_date     DATE            NOT NULL,
    amount           NUMERIC(14,2)   NOT NULL CHECK (amount > 0),
    -- Payment mode
    mode             VARCHAR(20)     NOT NULL
                                     CHECK (mode IN ('CASH','CHEQUE','NEFT','UPI','RTGS','OTHER')),
    reference        VARCHAR(100),   -- cheque no / UTR / UPI ref
    -- Prevents double-posting of the same payment
    idempotency_key  VARCHAR(100)    UNIQUE,
    created_by       BIGINT          REFERENCES users(id),
    created_at       TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

-- ── Payment ↔ Invoice Allocation (a payment may cover multiple invoices) ──
CREATE TABLE payment_allocations (
    id               BIGSERIAL       PRIMARY KEY,
    payment_id       BIGINT          NOT NULL REFERENCES payments(id),
    invoice_id       BIGINT          NOT NULL REFERENCES invoices(id),
    allocated_amount NUMERIC(14,2)   NOT NULL CHECK (allocated_amount > 0),
    UNIQUE (payment_id, invoice_id)
);

-- ── View: Invoice Outstanding (total - paid) ──────────────────
CREATE OR REPLACE VIEW v_invoice_outstanding AS
SELECT
    i.id                                             AS invoice_id,
    i.invoice_number,
    i.customer_id,
    i.invoice_date,
    i.total_amount,
    COALESCE(SUM(pa.allocated_amount), 0)            AS paid_amount,
    i.total_amount - COALESCE(SUM(pa.allocated_amount), 0) AS outstanding_amount,
    -- Ageing bucket (days from invoice date)
    CASE
        WHEN (CURRENT_DATE - i.invoice_date) BETWEEN 0  AND 30 THEN '0-30'
        WHEN (CURRENT_DATE - i.invoice_date) BETWEEN 31 AND 60 THEN '31-60'
        WHEN (CURRENT_DATE - i.invoice_date) BETWEEN 61 AND 90 THEN '61-90'
        ELSE '90+'
    END                                              AS ageing_bucket
FROM invoices i
LEFT JOIN payment_allocations pa ON pa.invoice_id = i.id
WHERE i.status = 'ISSUED'
GROUP BY i.id, i.invoice_number, i.customer_id, i.invoice_date, i.total_amount;
