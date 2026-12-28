CREATE TABLE credit_assessment (
    id CHAR(36) PRIMARY KEY,
    application_id CHAR(36) NOT NULL,
    provider_code VARCHAR(40) NOT NULL,
    provider_reference VARCHAR(60),
    score INT,
    score_band VARCHAR(20),
    status VARCHAR(20) NOT NULL,
    assessed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_credit_application (application_id, assessed_at)
);
