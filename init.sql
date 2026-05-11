CREATE TABLE IF NOT EXISTS user_accounts (
    id          BIGSERIAL PRIMARY KEY,
    user_id     VARCHAR(50)    UNIQUE NOT NULL,
    balance     DECIMAL(15,2)  NOT NULL DEFAULT 0.00,
    created_at  TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE IF NOT EXISTS payment_transactions (
    id              BIGSERIAL PRIMARY KEY,
    transaction_id  VARCHAR(50)    UNIQUE NOT NULL,
    sender_user_id  VARCHAR(50)    NOT NULL,
    receiver_user_id VARCHAR(50)   NOT NULL,
    amount          DECIMAL(15,2)  NOT NULL,
    currency        VARCHAR(10)    NOT NULL DEFAULT 'USD',
    status          VARCHAR(20)    NOT NULL DEFAULT 'INITIATED',
    description     TEXT,
    created_at      TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_transaction_id  ON payment_transactions(transaction_id);
CREATE INDEX idx_sender_user_id  ON payment_transactions(sender_user_id);
CREATE INDEX idx_receiver_user_id ON payment_transactions(receiver_user_id);
CREATE INDEX idx_status          ON payment_transactions(status);

INSERT INTO user_accounts (user_id, balance, created_at, updated_at) VALUES
('user1', 10000.00, NOW(), NOW()),
('user2', 5000.00, NOW(), NOW()),
('user3', 15000.00, NOW(), NOW()),
('user4', 8000.00, NOW(), NOW()),
('user5', 20000.00, NOW(), NOW())
ON CONFLICT (user_id) DO NOTHING;
