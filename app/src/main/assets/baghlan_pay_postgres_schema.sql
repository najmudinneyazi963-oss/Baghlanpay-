-- ============================================================================
-- Baghlan Pay (بغلان پی) - Relational Database Schema (PostgreSQL 15+)
-- Supports: Multi-currency wallets, Remittance, Hierarchical Agents,
--           Digital Services, Admin RBAC, Audit Logs & Support Tickets.
-- Financial Rule: All monetary columns use NUMERIC/DECIMAL (never FLOAT).
-- ============================================================================

-- 1. Users & Profiles
CREATE TABLE users (
    id              BIGSERIAL PRIMARY KEY,
    phone           VARCHAR(20) NOT NULL UNIQUE,
    full_name       VARCHAR(100) NOT NULL,
    email           VARCHAR(100),
    country         VARCHAR(2) NOT NULL CHECK (country IN ('IR', 'AF', 'TR')),
    password_hash   VARCHAR(255) NOT NULL,
    status          VARCHAR(16) NOT NULL DEFAULT 'active' CHECK (status IN ('active', 'blocked', 'pending')),
    kyc_level       SMALLINT NOT NULL DEFAULT 1,
    referrer_id     BIGINT REFERENCES users(id) ON DELETE SET NULL,
    deleted_at      TIMESTAMPTZ, -- Soft Delete
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_users_phone ON users(phone);
CREATE INDEX idx_users_status ON users(status) WHERE deleted_at IS NULL;

CREATE TABLE user_profiles (
    user_id         BIGINT PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    national_id     VARCHAR(40),
    address         TEXT,
    city            VARCHAR(80),
    birth_date      DATE,
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 2. Hierarchical Agents
CREATE TABLE agents (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    agent_code          VARCHAR(20) NOT NULL UNIQUE,
    level               VARCHAR(16) NOT NULL DEFAULT 'normal' CHECK (level IN ('normal', 'gold', 'vip')),
    commission_percent  NUMERIC(5,2) NOT NULL DEFAULT 3.00,
    parent_agent_id     BIGINT REFERENCES agents(id) ON DELETE SET NULL,
    status              VARCHAR(16) NOT NULL DEFAULT 'pending' CHECK (status IN ('active', 'pending', 'rejected')),
    total_sales         NUMERIC(18,2) NOT NULL DEFAULT 0.00,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_agents_parent ON agents(parent_agent_id);
CREATE INDEX idx_agents_status ON agents(status);

-- 3. Multi-Currency Wallets & Append-Only Ledger
CREATE TABLE wallets (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    currency        VARCHAR(8) NOT NULL CHECK (currency IN ('IRR', 'AFN', 'TRY', 'USD', 'USDT')),
    balance         NUMERIC(18,4) NOT NULL DEFAULT 0.0000 CHECK (balance >= 0),
    locked_balance  NUMERIC(18,4) NOT NULL DEFAULT 0.0000 CHECK (locked_balance >= 0),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (user_id, currency)
);

-- Append-Only Ledger (never UPDATE or DELETE rows)
CREATE TABLE wallet_transactions (
    id              BIGSERIAL PRIMARY KEY,
    wallet_id       BIGINT NOT NULL REFERENCES wallets(id) ON DELETE RESTRICT,
    type            VARCHAR(24) NOT NULL CHECK (type IN ('deposit', 'withdraw', 'transfer', 'commission')),
    amount          NUMERIC(18,4) NOT NULL,
    balance_after   NUMERIC(18,4) NOT NULL,
    reference_id    VARCHAR(40) NOT NULL,
    description     TEXT,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_wallet_tx_wallet_created ON wallet_transactions(wallet_id, created_at DESC);

-- 4. Transactions & Remittances (Partitioned Monthly by created_at)
CREATE TABLE transactions (
    id              BIGSERIAL,
    tracking_code   VARCHAR(30) NOT NULL,
    user_id         BIGINT NOT NULL REFERENCES users(id),
    agent_id        BIGINT REFERENCES agents(id),
    type            VARCHAR(24) NOT NULL CHECK (type IN ('remittance', 'topup', 'digital_service', 'exchange', 'commission')),
    from_currency   VARCHAR(8) NOT NULL,
    to_currency     VARCHAR(8) NOT NULL,
    amount          NUMERIC(18,4) NOT NULL,
    fee             NUMERIC(18,4) NOT NULL DEFAULT 0.0000,
    receive_amount  NUMERIC(18,4) NOT NULL,
    status          VARCHAR(20) NOT NULL DEFAULT 'pending' CHECK (status IN ('pending', 'processing', 'success', 'failed', 'cancelled')),
    payment_method  VARCHAR(50) NOT NULL,
    gateway_ref     VARCHAR(100),
    from_country    VARCHAR(2) NOT NULL CHECK (from_country IN ('IR', 'AF', 'TR')),
    to_country      VARCHAR(2) NOT NULL CHECK (to_country IN ('IR', 'AF', 'TR')),
    receiver_name   VARCHAR(100),
    receiver_phone  VARCHAR(20),
    description     TEXT,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    PRIMARY KEY (id, created_at)
) PARTITION BY RANGE (created_at);

CREATE INDEX idx_tx_tracking_code ON transactions(tracking_code);
CREATE INDEX idx_tx_user_created ON transactions(user_id, created_at DESC);
CREATE INDEX idx_tx_status ON transactions(status);

-- Example monthly partition
CREATE TABLE transactions_2026_11 PARTITION OF transactions
    FOR VALUES FROM ('2026-11-01 00:00:00+00') TO ('2026-12-01 00:00:00+00');

-- 5. Digital Services & Orders
CREATE TABLE products (
    id          BIGSERIAL PRIMARY KEY,
    category    VARCHAR(24) NOT NULL CHECK (category IN ('internet', 'charge', 'game', 'credit_card', 'other')),
    name        VARCHAR(150) NOT NULL,
    name_fa     VARCHAR(150) NOT NULL,
    description TEXT,
    price_irr   NUMERIC(18,2) NOT NULL,
    price_afn   NUMERIC(18,2) NOT NULL,
    price_try   NUMERIC(18,2) NOT NULL,
    price_usd   NUMERIC(18,2) NOT NULL,
    stock       INT NOT NULL DEFAULT 0,
    is_active   BOOLEAN NOT NULL DEFAULT TRUE,
    provider    VARCHAR(50) NOT NULL,
    deleted_at  TIMESTAMPTZ, -- Soft Delete
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE product_orders (
    id              BIGSERIAL PRIMARY KEY,
    transaction_id  BIGINT NOT NULL,
    product_id      BIGINT NOT NULL REFERENCES products(id),
    quantity        INT NOT NULL DEFAULT 1,
    unit_price      NUMERIC(18,4) NOT NULL,
    status          VARCHAR(20) NOT NULL DEFAULT 'pending',
    activation_code VARCHAR(120),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 6. Exchange Rates
CREATE TABLE exchange_rates (
    id              BIGSERIAL PRIMARY KEY,
    from_currency   VARCHAR(8) NOT NULL,
    to_currency     VARCHAR(8) NOT NULL,
    rate            NUMERIC(18,6) NOT NULL,
    margin          NUMERIC(5,2) NOT NULL DEFAULT 1.00,
    is_manual       BOOLEAN NOT NULL DEFAULT FALSE,
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (from_currency, to_currency)
);

-- 7. Admin Panel RBAC & Audit Logs
CREATE TABLE roles (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(32) NOT NULL UNIQUE CHECK (name IN ('super_admin', 'finance', 'support', 'operator')),
    permissions JSONB NOT NULL DEFAULT '{}'::jsonb
);

CREATE TABLE admins (
    id              BIGSERIAL PRIMARY KEY,
    username        VARCHAR(50) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    full_name       VARCHAR(100) NOT NULL,
    role_id         BIGINT NOT NULL REFERENCES roles(id),
    is_active       BOOLEAN NOT NULL DEFAULT TRUE,
    last_login      TIMESTAMPTZ,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE admin_logs (
    id          BIGSERIAL PRIMARY KEY,
    admin_id    BIGINT NOT NULL REFERENCES admins(id),
    action      VARCHAR(120) NOT NULL,
    ip          INET,
    details     JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_admin_logs_created ON admin_logs(created_at DESC);

-- 8. Support Tickets & Messages
CREATE TABLE tickets (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL REFERENCES users(id),
    subject             VARCHAR(200) NOT NULL,
    status              VARCHAR(20) NOT NULL DEFAULT 'open',
    priority            VARCHAR(16) NOT NULL DEFAULT 'normal',
    assigned_admin_id   BIGINT REFERENCES admins(id),
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE ticket_messages (
    id          BIGSERIAL PRIMARY KEY,
    ticket_id   BIGINT NOT NULL REFERENCES tickets(id) ON DELETE CASCADE,
    sender_type VARCHAR(10) NOT NULL CHECK (sender_type IN ('user', 'admin')),
    message     TEXT NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 9. Deposit Slips (Per-Currency Bank / Exchange Receipts)
CREATE TABLE deposit_slips (
    id                  BIGSERIAL PRIMARY KEY,
    tracking_code       VARCHAR(30) NOT NULL UNIQUE,
    user_id             BIGINT NOT NULL REFERENCES users(id),
    currency            VARCHAR(8) NOT NULL CHECK (currency IN ('IRR', 'AFN', 'TRY', 'USD', 'USDT')),
    destination_account VARCHAR(160) NOT NULL,
    amount              NUMERIC(18,4) NOT NULL CHECK (amount > 0),
    purpose             VARCHAR(32) NOT NULL CHECK (purpose IN ('wallet_topup', 'remittance_payment', 'digital_service', 'other')),
    order_code          VARCHAR(40),
    image_urls          JSONB NOT NULL DEFAULT '[]'::jsonb,
    description         TEXT,
    status              VARCHAR(20) NOT NULL DEFAULT 'pending' CHECK (status IN ('pending', 'approved', 'rejected')),
    admin_note          TEXT,
    reviewed_by         BIGINT REFERENCES admins(id),
    reviewed_at         TIMESTAMPTZ,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_deposit_slips_currency_status ON deposit_slips(currency, status, created_at DESC);
