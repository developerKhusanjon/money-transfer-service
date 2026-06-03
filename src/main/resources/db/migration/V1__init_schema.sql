CREATE TABLE accounts (
    id BIGSERIAL PRIMARY KEY,
    account_number VARCHAR(50) NOT NULL UNIQUE,
    balance NUMERIC(19, 4) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE transfer_records (
    id BIGSERIAL PRIMARY KEY,
    idempotency_key VARCHAR(255) NOT NULL UNIQUE,
    source_account_number VARCHAR(50) NOT NULL,
    destination_account_number VARCHAR(50) NOT NULL,
    amount NUMERIC(19, 4) NOT NULL,
    timestamp TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL
);

-- Seed baseline data for initial testing
INSERT INTO accounts (account_number, balance, version) VALUES ('ACC-1111', 5000.0000, 0);
INSERT INTO accounts (account_number, balance, version) VALUES ('ACC-2222', 1500.0000, 0);