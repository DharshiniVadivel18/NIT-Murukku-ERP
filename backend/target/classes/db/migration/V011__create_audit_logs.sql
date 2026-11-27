-- =============================================================
-- V011 : Audit Logs
--        Who changed what, when, old/new values as JSONB
-- =============================================================

CREATE TABLE audit_logs (
    id           BIGSERIAL    PRIMARY KEY,
    user_id      BIGINT       REFERENCES users(id),   -- NULL for system actions
    entity_name  VARCHAR(100) NOT NULL,
    entity_id    BIGINT,
    action       VARCHAR(50)  NOT NULL
                              CHECK (action IN (
                                  'CREATE','UPDATE','DELETE',
                                  'LOGIN','LOGOUT','LOGIN_FAILED',
                                  'APPROVE','REJECT',
                                  'DISPATCH','INVOICE','PAYMENT',
                                  'PRODUCTION_COMPLETE','ADJUSTMENT'
                              )),
    old_values   JSONB,
    new_values   JSONB,
    trace_id     VARCHAR(100),   -- MDC traceId from request
    ip_address   VARCHAR(50),
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

-- Audit logs are append-only too
CREATE OR REPLACE FUNCTION prevent_audit_mutation()
RETURNS TRIGGER AS $$
BEGIN
    RAISE EXCEPTION
        'audit_logs is append-only. Row id=% cannot be modified.', OLD.id
        USING ERRCODE = 'integrity_constraint_violation';
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_audit_no_update
    BEFORE UPDATE ON audit_logs
    FOR EACH ROW EXECUTE FUNCTION prevent_audit_mutation();

CREATE TRIGGER trg_audit_no_delete
    BEFORE DELETE ON audit_logs
    FOR EACH ROW EXECUTE FUNCTION prevent_audit_mutation();
