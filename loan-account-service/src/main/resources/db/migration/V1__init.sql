CREATE TABLE loan_account (
    id CHAR(36) PRIMARY KEY,
    application_id CHAR(36) NOT NULL,
    customer_id CHAR(36) NOT NULL,
    principal DECIMAL(15,2) NOT NULL,
    annual_rate DECIMAL(6,3) NOT NULL,
    tenure_months INT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    schedule_start_date DATE NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_loan_account_application UNIQUE (application_id),
    INDEX idx_loan_account_customer (customer_id)
);

CREATE TABLE emi_schedule (
    id CHAR(36) PRIMARY KEY,
    loan_account_id CHAR(36) NOT NULL,
    installment_no INT NOT NULL,
    due_date DATE NOT NULL,
    principal_due DECIMAL(15,2) NOT NULL,
    interest_due DECIMAL(15,2) NOT NULL,
    total_due DECIMAL(15,2) NOT NULL,
    principal_balance DECIMAL(15,2) NOT NULL,
    status VARCHAR(24) NOT NULL DEFAULT 'DUE',
    CONSTRAINT uq_emi_installment UNIQUE (loan_account_id, installment_no),
    INDEX idx_emi_due_status (due_date, status)
);

CREATE TABLE repayment (
    id CHAR(36) PRIMARY KEY,
    loan_account_id CHAR(36) NOT NULL,
    idempotency_key VARCHAR(100) NOT NULL,
    installment_no INT NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    reference VARCHAR(100),
    principal DECIMAL(15,2),
    interest DECIMAL(15,2),
    fee DECIMAL(15,2) DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_repayment_idempotency UNIQUE (idempotency_key),
    INDEX idx_repayment_account (loan_account_id, created_at)
);
