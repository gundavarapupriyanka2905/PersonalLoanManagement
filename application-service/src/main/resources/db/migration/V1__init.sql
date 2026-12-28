CREATE TABLE loan_application (
    id CHAR(36) PRIMARY KEY,
    customer_id CHAR(36) NOT NULL,
    product_id CHAR(36) NOT NULL,
    requested_amount DECIMAL(15,2) NOT NULL,
    requested_months INT NOT NULL,
    purpose VARCHAR(120) NOT NULL,
    status VARCHAR(40) NOT NULL,
    policy_version VARCHAR(40),
    terms_snapshot TEXT,
    version BIGINT NOT NULL DEFAULT 0,
    submitted_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_app_amount_positive CHECK (requested_amount > 0),
    CONSTRAINT chk_app_months_positive CHECK (requested_months > 0),
    INDEX idx_app_customer_status (customer_id, status),
    INDEX idx_app_status (status),
    INDEX idx_app_submitted_at (submitted_at)
);

CREATE TABLE application_status_history (
    id CHAR(36) PRIMARY KEY,
    application_id CHAR(36) NOT NULL,
    from_status VARCHAR(40),
    to_status VARCHAR(40) NOT NULL,
    note VARCHAR(255),
    actor_id CHAR(36),
    changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_history_application (application_id, changed_at)
);
