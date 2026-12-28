CREATE TABLE disbursement (
    id CHAR(36) PRIMARY KEY,
    application_id CHAR(36) NOT NULL,
    idempotency_key VARCHAR(100) NOT NULL,
    gross_amount DECIMAL(15,2) NOT NULL,
    fee_amount DECIMAL(15,2) NOT NULL DEFAULT 0,
    net_amount DECIMAL(15,2) NOT NULL,
    status VARCHAR(30) NOT NULL,
    transaction_ref VARCHAR(100),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_disbursement_idempotency UNIQUE (idempotency_key),
    CONSTRAINT uq_disbursement_transaction UNIQUE (transaction_ref),
    CONSTRAINT chk_disb_net_nonnegative CHECK (net_amount >= 0),
    INDEX idx_disbursement_application (application_id, created_at)
);
