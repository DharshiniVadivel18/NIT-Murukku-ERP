-- =============================================================
-- V007 : GST Invoicing, Credit Notes, Invoice Sequences
-- =============================================================

-- ── Invoice Sequence (gap-free, per financial year) ───────────
-- Locked with SELECT … FOR UPDATE in InvoiceService.nextInvoiceNumber()
CREATE TABLE invoice_sequences (
    id              BIGSERIAL   PRIMARY KEY,
    -- financial_year: the starting year, e.g. 2026 means FY 2026-27
    financial_year  INT         NOT NULL UNIQUE,
    last_number     INT         NOT NULL DEFAULT 0 CHECK (last_number >= 0)
);

-- ── Invoices ──────────────────────────────────────────────────
CREATE TABLE invoices (
    id               BIGSERIAL       PRIMARY KEY,
    order_id         BIGINT          REFERENCES sales_orders(id),
    customer_id      BIGINT          NOT NULL REFERENCES customers(id),
    -- Format: INV/2026-27/0001  (gap-free, assigned at creation, never recycled)
    invoice_number   VARCHAR(30)     NOT NULL UNIQUE,
    invoice_date     DATE            NOT NULL,
    -- GST place of supply = customer's state code
    place_of_supply  VARCHAR(5)      NOT NULL,
    -- TRUE → IGST applies; FALSE → CGST+SGST applies
    is_inter_state   BOOLEAN         NOT NULL,
    taxable_amount   NUMERIC(14,2)   NOT NULL CHECK (taxable_amount >= 0),
    -- One of CGST+SGST OR IGST will be non-zero; the other = 0
    cgst_amount      NUMERIC(14,2)   NOT NULL DEFAULT 0 CHECK (cgst_amount >= 0),
    sgst_amount      NUMERIC(14,2)   NOT NULL DEFAULT 0 CHECK (sgst_amount >= 0),
    igst_amount      NUMERIC(14,2)   NOT NULL DEFAULT 0 CHECK (igst_amount >= 0),
    total_amount     NUMERIC(14,2)   NOT NULL CHECK (total_amount >= 0),
    status           VARCHAR(15)     NOT NULL DEFAULT 'ISSUED'
                                     CHECK (status IN ('DRAFT','ISSUED','CANCELLED')),
    -- Prevents duplicate invoice generation for the same order
    idempotency_key  VARCHAR(100)    UNIQUE,
    created_by       BIGINT          REFERENCES users(id),
    created_at       TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

-- ── Invoice Line Items ────────────────────────────────────────
CREATE TABLE invoice_items (
    id              BIGSERIAL       PRIMARY KEY,
    invoice_id      BIGINT          NOT NULL REFERENCES invoices(id) ON DELETE CASCADE,
    product_id      BIGINT          NOT NULL REFERENCES products(id),
    hsn_code        VARCHAR(20)     NOT NULL,
    quantity        NUMERIC(14,3)   NOT NULL CHECK (quantity > 0),
    unit_id         BIGINT          NOT NULL REFERENCES units(id),
    unit_price      NUMERIC(14,2)   NOT NULL CHECK (unit_price >= 0),
    -- taxable_amount = quantity * unit_price (rounded to 2dp per line)
    taxable_amount  NUMERIC(14,2)   NOT NULL CHECK (taxable_amount >= 0),
    gst_rate        NUMERIC(5,2)    NOT NULL CHECK (gst_rate >= 0),
    cgst_amount     NUMERIC(14,2)   NOT NULL DEFAULT 0 CHECK (cgst_amount >= 0),
    sgst_amount     NUMERIC(14,2)   NOT NULL DEFAULT 0 CHECK (sgst_amount >= 0),
    igst_amount     NUMERIC(14,2)   NOT NULL DEFAULT 0 CHECK (igst_amount >= 0),
    -- line_total = taxable_amount + cgst + sgst + igst
    line_total      NUMERIC(14,2)   NOT NULL CHECK (line_total >= 0)
);

-- ── Credit Notes (corrections instead of invoice deletion) ────
CREATE TABLE credit_notes (
    id                 BIGSERIAL       PRIMARY KEY,
    invoice_id         BIGINT          NOT NULL REFERENCES invoices(id),
    credit_note_number VARCHAR(30)     NOT NULL UNIQUE,
    credit_note_date   DATE            NOT NULL,
    reason             TEXT            NOT NULL,
    amount             NUMERIC(14,2)   NOT NULL CHECK (amount > 0),
    created_by         BIGINT          REFERENCES users(id),
    created_at         TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

-- ── Invoice immutability: once ISSUED, only status transitions allowed ──
CREATE OR REPLACE FUNCTION prevent_invoice_field_edit()
RETURNS TRIGGER AS $$
BEGIN
    -- Allow only status changes on issued invoices
    IF OLD.status = 'ISSUED' THEN
        IF  OLD.invoice_number   <> NEW.invoice_number
         OR OLD.customer_id      <> NEW.customer_id
         OR OLD.taxable_amount   <> NEW.taxable_amount
         OR OLD.total_amount     <> NEW.total_amount
         OR OLD.invoice_date     <> NEW.invoice_date
        THEN
            RAISE EXCEPTION
                'Issued invoice % is immutable. Issue a credit note to correct it.',
                OLD.invoice_number
                USING ERRCODE = 'integrity_constraint_violation';
        END IF;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_invoice_immutable
    BEFORE UPDATE ON invoices
    FOR EACH ROW EXECUTE FUNCTION prevent_invoice_field_edit();
