-- =============================================================
-- V012 : Indexes for Performance
-- =============================================================

-- ── Users ─────────────────────────────────────────────────────
CREATE INDEX idx_users_username        ON users(username);
CREATE INDEX idx_users_email           ON users(email);
CREATE INDEX idx_users_active          ON users(active);

-- ── Inventory Ledger (most-queried table) ─────────────────────
CREATE INDEX idx_inv_item              ON inventory_transactions(item_type, item_id);
CREATE INDEX idx_inv_date              ON inventory_transactions(txn_date DESC);
CREATE INDEX idx_inv_source            ON inventory_transactions(source_doc_type, source_doc_id);
CREATE INDEX idx_inv_txn_type          ON inventory_transactions(txn_type);
-- Composite for balance query
CREATE INDEX idx_inv_balance_query     ON inventory_transactions(item_type, item_id, unit_id);

-- ── Sales Orders ──────────────────────────────────────────────
CREATE INDEX idx_so_customer           ON sales_orders(customer_id);
CREATE INDEX idx_so_salesman           ON sales_orders(salesman_id);
CREATE INDEX idx_so_status             ON sales_orders(status);
CREATE INDEX idx_so_date               ON sales_orders(order_date DESC);
CREATE INDEX idx_so_created_by         ON sales_orders(created_by);

-- ── Invoices ──────────────────────────────────────────────────
CREATE INDEX IF NOT EXISTS idx_invoices_customer     ON invoices(customer_id);
CREATE INDEX IF NOT EXISTS idx_invoices_date         ON invoices(invoice_date DESC);
CREATE INDEX IF NOT EXISTS idx_invoices_order        ON invoices(order_id);
CREATE INDEX IF NOT EXISTS idx_invoices_status       ON invoices(status);
CREATE INDEX IF NOT EXISTS idx_invoices_fy           ON invoices(invoice_number);  -- for GST register sorting

-- ── Payments ──────────────────────────────────────────────────
CREATE INDEX idx_pay_customer          ON payments(customer_id);
CREATE INDEX idx_pay_date              ON payments(payment_date DESC);

-- ── Payment Allocations ───────────────────────────────────────
CREATE INDEX idx_palloc_invoice        ON payment_allocations(invoice_id);
CREATE INDEX idx_palloc_payment        ON payment_allocations(payment_id);

-- ── Production ────────────────────────────────────────────────
CREATE INDEX idx_prun_date             ON production_runs(run_date DESC);
CREATE INDEX idx_prun_status           ON production_runs(status);
CREATE INDEX idx_prun_bom              ON production_runs(bom_id);
CREATE INDEX idx_pcon_run              ON production_consumption(run_id);
CREATE INDEX idx_pcon_flagged          ON production_consumption(is_flagged) WHERE is_flagged = TRUE;

-- ── Purchases ─────────────────────────────────────────────────
CREATE INDEX idx_pur_supplier          ON purchases(supplier_id);
CREATE INDEX idx_pur_date              ON purchases(purchase_date DESC);
CREATE INDEX idx_pur_status            ON purchases(status);

-- ── Audit Logs ────────────────────────────────────────────────
CREATE INDEX idx_alog_entity           ON audit_logs(entity_name, entity_id);
CREATE INDEX idx_alog_user             ON audit_logs(user_id);
CREATE INDEX idx_alog_created          ON audit_logs(created_at DESC);
CREATE INDEX idx_alog_action           ON audit_logs(action);

-- ── BOM ───────────────────────────────────────────────────────
CREATE INDEX idx_bom_product           ON boms(product_id);
CREATE INDEX idx_bom_current           ON boms(product_id) WHERE is_current = TRUE;

-- ── Raw Materials ─────────────────────────────────────────────
CREATE INDEX idx_rm_type               ON raw_materials(material_type);
CREATE INDEX idx_rm_active             ON raw_materials(active);

-- ── Customers ─────────────────────────────────────────────────
CREATE INDEX idx_cust_state            ON customers(state_code);
CREATE INDEX idx_cust_active           ON customers(active);

-- ── Salesman-Customer ─────────────────────────────────────────
CREATE INDEX idx_sc_salesman           ON salesman_customers(salesman_id);
CREATE INDEX idx_sc_customer           ON salesman_customers(customer_id);
