CREATE TABLE users (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(120) NOT NULL,
    email       VARCHAR(180) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE accounts (
    id               BIGSERIAL PRIMARY KEY,
    name             VARCHAR(120)      NOT NULL,
    type             VARCHAR(30)       NOT NULL,
    initial_balance  NUMERIC(19, 2)    NOT NULL,
    current_balance  NUMERIC(19, 2)    NOT NULL,
    user_id          BIGINT            NOT NULL REFERENCES users (id),
    created_at       TIMESTAMP         NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE categories (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(120) NOT NULL,
    type        VARCHAR(10)  NOT NULL CHECK (type IN ('INCOME', 'EXPENSE')),
    user_id     BIGINT       NOT NULL REFERENCES users (id),
    CONSTRAINT uk_categories_user_name UNIQUE (user_id, name)
);

CREATE TABLE transactions (
    id              BIGSERIAL PRIMARY KEY,
    description     VARCHAR(255)   NOT NULL,
    amount          NUMERIC(19, 2) NOT NULL CHECK (amount > 0),
    type            VARCHAR(10)    NOT NULL CHECK (type IN ('INCOME', 'EXPENSE')),
    transaction_date DATE          NOT NULL,
    account_id      BIGINT         NOT NULL REFERENCES accounts (id),
    category_id     BIGINT         NOT NULL REFERENCES categories (id),
    created_at      TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_transactions_account ON transactions (account_id);
CREATE INDEX idx_transactions_category ON transactions (category_id);
CREATE INDEX idx_transactions_date ON transactions (transaction_date);

CREATE TABLE budgets (
    id               BIGSERIAL PRIMARY KEY,
    monthly_limit    NUMERIC(19, 2) NOT NULL CHECK (monthly_limit >= 0),
    reference_month  DATE           NOT NULL,
    category_id      BIGINT         NOT NULL REFERENCES categories (id),
    user_id          BIGINT         NOT NULL REFERENCES users (id),
    CONSTRAINT uk_budgets_category_month UNIQUE (category_id, reference_month)
);

CREATE TABLE goals (
    id              BIGSERIAL PRIMARY KEY,
    name            VARCHAR(120)    NOT NULL,
    target_amount   NUMERIC(19, 2)  NOT NULL CHECK (target_amount > 0),
    current_amount  NUMERIC(19, 2)  NOT NULL DEFAULT 0 CHECK (current_amount >= 0),
    deadline        DATE,
    user_id         BIGINT          NOT NULL REFERENCES users (id),
    created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP
);
