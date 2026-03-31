-- =========================
-- RAW MESSAGES (INPUT LAYER)
-- =========================
CREATE TABLE IF NOT EXISTS raw_messages (
    id SERIAL PRIMARY KEY,
    raw_data TEXT NOT NULL,
    format VARCHAR(20),
    received_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =========================
-- TRANSACTIONS (PROCESSED DATA)
-- =========================
CREATE TABLE IF NOT EXISTS transactions (
    id SERIAL PRIMARY KEY,
    raw_message_id INT UNIQUE,
    transaction_ref VARCHAR(50),
    amount DECIMAL(12,2),
    currency VARCHAR(10),
    status VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_raw_message
        FOREIGN KEY (raw_message_id)
        REFERENCES raw_messages(id)
        ON DELETE CASCADE
);

-- =========================
-- FIELD MAPPINGS (DYNAMIC ENGINE)
-- =========================
CREATE TABLE IF NOT EXISTS field_mappings (
    id SERIAL PRIMARY KEY,
    source_field VARCHAR(50),
    target_field VARCHAR(50),
    data_type VARCHAR(20)
);

-- =========================
-- LOGS (ERROR / DEBUG)
-- =========================
CREATE TABLE IF NOT EXISTS logs (
    id SERIAL PRIMARY KEY,
    raw_message_id INT,
    message TEXT,
    log_level VARCHAR(10),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_log_message
        FOREIGN KEY (raw_message_id)
        REFERENCES raw_messages(id)
        ON DELETE CASCADE
);

-- =========================
-- TRANSACTION DETAILS (ONE-TO-ONE)
-- =========================
CREATE TABLE IF NOT EXISTS transaction_details (
    id SERIAL PRIMARY KEY,
    transaction_id INT UNIQUE NOT NULL,
    mti VARCHAR(10),
    processing_code VARCHAR(10),
    response_code VARCHAR(10),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_transaction_details
        FOREIGN KEY (transaction_id)
        REFERENCES transactions(id)
        ON DELETE CASCADE
);

-- =========================
-- TAGS (MANY-TO-MANY)
-- =========================
CREATE TABLE IF NOT EXISTS tags (
    id SERIAL PRIMARY KEY,
    name VARCHAR(50) UNIQUE NOT NULL
);

CREATE TABLE IF NOT EXISTS transaction_tags (
    transaction_id INT NOT NULL,
    tag_id INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (transaction_id, tag_id),
    CONSTRAINT fk_transaction_tag_tx
        FOREIGN KEY (transaction_id)
        REFERENCES transactions(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_transaction_tag_tag
        FOREIGN KEY (tag_id)
        REFERENCES tags(id)
        ON DELETE CASCADE
);
