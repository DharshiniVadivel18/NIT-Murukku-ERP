-- =============================================================
-- V001 : Users, Roles, User-Roles
-- =============================================================

CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- ── Roles ─────────────────────────────────────────────────────
CREATE TABLE roles (
    id          BIGSERIAL    PRIMARY KEY,
    name        VARCHAR(50)  NOT NULL UNIQUE,
    description VARCHAR(255)
);

-- ── Users ─────────────────────────────────────────────────────
CREATE TABLE users (
    id                    BIGSERIAL     PRIMARY KEY,
    username              VARCHAR(50)   NOT NULL UNIQUE,
    email                 VARCHAR(100)  NOT NULL UNIQUE,
    password_hash         VARCHAR(255)  NOT NULL,
    full_name             VARCHAR(100)  NOT NULL,
    active                BOOLEAN       NOT NULL DEFAULT TRUE,
    failed_login_attempts INT           NOT NULL DEFAULT 0,
    locked_until          TIMESTAMPTZ,
    created_at            TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    updated_at            TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

-- ── User ↔ Role (M:N) ─────────────────────────────────────────
CREATE TABLE user_roles (
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role_id BIGINT NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

-- ── Auto-update updated_at trigger ────────────────────────────
CREATE OR REPLACE FUNCTION set_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_users_updated_at
    BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
