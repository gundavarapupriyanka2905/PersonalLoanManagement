-- PLMS - create all databases, tables and seed data for MySQL 8.
-- Run this whole script once in HeidiSQL. Safe to run on empty schemas.
-- If Flyway later runs too, let it own the schema; do not mix both on the same DB.

-- 1) Databases
CREATE DATABASE IF NOT EXISTS auth_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS customer_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS product_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS application_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS eligibility_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS credit_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS document_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS approval_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS disbursement_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS loan_account_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS notification_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS audit_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 2) Tables + seed, per service

-- ===== auth_db (auth-service) =====
USE auth_db;
-- from V1__init.sql
CREATE TABLE users (
    id CHAR(36) PRIMARY KEY,
    email VARCHAR(254) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_users_email UNIQUE (email)
);

CREATE TABLE user_roles (
    user_id CHAR(36) NOT NULL,
    role_code VARCHAR(40) NOT NULL,
    PRIMARY KEY (user_id, role_code),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

CREATE TABLE refresh_tokens (
    id CHAR(36) PRIMARY KEY,
    user_id CHAR(36) NOT NULL,
    token_hash VARCHAR(100) NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    revoked_at TIMESTAMP NULL,
    replaced_by_id CHAR(36) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_refresh_token_hash UNIQUE (token_hash),
    INDEX idx_refresh_user_status (user_id, revoked_at)
);

CREATE TABLE password_reset_tokens (
    id CHAR(36) PRIMARY KEY,
    user_id CHAR(36) NOT NULL,
    token_hash VARCHAR(100) NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    used_at TIMESTAMP NULL,
    CONSTRAINT uq_reset_token_hash UNIQUE (token_hash),
    INDEX idx_reset_user (user_id)
);
-- from V2__seed_staff.sql
-- Seed staff and admin accounts. Demo password for all: Password@123
-- Generated BCrypt hashes. Change these before any shared or real use.

INSERT INTO users (id, email, password_hash, status) VALUES
  ('f0121607-8be3-4ced-8b4d-fbc5d8fd5fa1', '[email protected]', '$2b$10$rv7RnHWtEi5RBGDOvfksg.3tyFIMO4WDcQD7u6KWRXX3MDHBlfAvO', 'ACTIVE'),
  ('41244307-e60a-4e05-bb1b-084aa6234980', '[email protected]', '$2b$10$VJoYzzZI67mfU0MotPzSTOqOZANdHaMR7kU2h960Utnv5E0h/mceS', 'ACTIVE'),
  ('b5c05909-7bad-4efe-8877-6d726ed19db6', '[email protected]', '$2b$10$v2PAjOZkn8S.3KwlNy9AOe0CX9L.c4yICLjXlpKKYiXT/vhQoIxQO', 'ACTIVE'),
  ('88b00951-4a09-45f6-9a63-ac9100011ab1', '[email protected]', '$2b$10$il8OFxhdr1l9hFi.LO7RFufSazl6zexzOGnv5UiDndMw0qgoL5EFW', 'ACTIVE'),
  ('bbda0199-ec85-405d-b4dd-ae19110ef1c4', '[email protected]', '$2b$10$aaSUe.pDJZPoTs4UvClN4OvVmMhxbDgCx301hwGKFNm8qhAxaqXzO', 'ACTIVE'),
  ('6221565e-9f5b-49e9-9175-da1eaa64511b', '[email protected]', '$2b$10$2OtiuPq6fHF2vOuKpl/wou87uPn3iXIAbMtHzplGY6UhT2HrDBOwa', 'ACTIVE');

INSERT INTO user_roles (user_id, role_code) VALUES
  ('f0121607-8be3-4ced-8b4d-fbc5d8fd5fa1', 'ADMIN'),
  ('41244307-e60a-4e05-bb1b-084aa6234980', 'LOAN_OFFICER'),
  ('b5c05909-7bad-4efe-8877-6d726ed19db6', 'CREDIT_ANALYST'),
  ('88b00951-4a09-45f6-9a63-ac9100011ab1', 'DOCUMENT_VERIFIER'),
  ('bbda0199-ec85-405d-b4dd-ae19110ef1c4', 'LOAN_APPROVER'),
  ('6221565e-9f5b-49e9-9175-da1eaa64511b', 'FINANCE_OFFICER');

-- ===== customer_db (customer-service) =====
USE customer_db;
-- from V1__init.sql
CREATE TABLE customer_profile (
    id CHAR(36) PRIMARY KEY,
    user_id CHAR(36) NOT NULL,
    full_name VARCHAR(120),
    date_of_birth DATE,
    phone VARCHAR(20),
    address VARCHAR(255),
    employment_type VARCHAR(30),
    monthly_income DECIMAL(15,2),
    existing_monthly_obligations DECIMAL(15,2),
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_customer_user UNIQUE (user_id)
);

-- ===== product_db (product-service) =====
USE product_db;
-- from V1__init.sql
CREATE TABLE loan_product (
    id CHAR(36) PRIMARY KEY,
    code VARCHAR(40) NOT NULL,
    name VARCHAR(120) NOT NULL,
    description VARCHAR(500),
    min_amount DECIMAL(15,2) NOT NULL,
    max_amount DECIMAL(15,2) NOT NULL,
    min_months INT NOT NULL,
    max_months INT NOT NULL,
    annual_rate DECIMAL(6,3) NOT NULL,
    processing_fee_percent DECIMAL(6,3) NOT NULL DEFAULT 0,
    interest_method VARCHAR(30) NOT NULL DEFAULT 'REDUCING_BALANCE',
    active_from DATE,
    active_to DATE,
    policy_version VARCHAR(40) NOT NULL DEFAULT 'PERSONAL-2026.1',
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_product_code UNIQUE (code),
    CONSTRAINT chk_amount_range CHECK (max_amount >= min_amount),
    CONSTRAINT chk_month_range CHECK (max_months >= min_months)
);
-- from V2__seed_products.sql
INSERT INTO loan_product
  (id, code, name, description, min_amount, max_amount, min_months, max_months, annual_rate, processing_fee_percent, interest_method, policy_version, active)
VALUES
  (UUID(), 'PERSONAL-FLEX', 'Personal Flex Loan',
   'Flexible unsecured personal loan for everyday needs with a wide tenure range.',
   50000.00, 1500000.00, 6, 60, 12.000, 1.000, 'REDUCING_BALANCE', 'PERSONAL-2026.1', TRUE),
  (UUID(), 'PERSONAL-PLUS', 'Personal Plus Loan',
   'Higher-value personal loan with competitive rates for salaried applicants.',
   100000.00, 3000000.00, 12, 72, 10.500, 1.250, 'REDUCING_BALANCE', 'PERSONAL-2026.1', TRUE),
  (UUID(), 'DEBT-CONSOLIDATION', 'Debt Consolidation Loan',
   'Consolidate existing obligations into a single predictable monthly payment.',
   75000.00, 2000000.00, 12, 60, 13.500, 1.500, 'REDUCING_BALANCE', 'PERSONAL-2026.1', TRUE);

-- ===== application_db (application-service) =====
USE application_db;
-- from V1__init.sql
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

-- ===== eligibility_db (eligibility-service) =====
USE eligibility_db;
-- from V1__init.sql
CREATE TABLE assessment (
    id CHAR(36) PRIMARY KEY,
    application_id CHAR(36) NOT NULL,
    policy_version VARCHAR(40) NOT NULL,
    outcome VARCHAR(30) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_assessment_application (application_id, created_at)
);

CREATE TABLE rule_result (
    id CHAR(36) PRIMARY KEY,
    assessment_id CHAR(36) NOT NULL,
    rule_code VARCHAR(40) NOT NULL,
    result VARCHAR(20) NOT NULL,
    reason_code VARCHAR(60),
    reason VARCHAR(255),
    CONSTRAINT fk_rule_assessment FOREIGN KEY (assessment_id) REFERENCES assessment (id) ON DELETE CASCADE,
    INDEX idx_rule_assessment (assessment_id)
);

-- ===== credit_db (credit-service) =====
USE credit_db;
-- from V1__init.sql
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

-- ===== document_db (document-service) =====
USE document_db;
-- from V1__init.sql
CREATE TABLE document_metadata (
    id CHAR(36) PRIMARY KEY,
    application_id CHAR(36) NOT NULL,
    category VARCHAR(40) NOT NULL,
    object_key VARCHAR(200) NOT NULL,
    file_name_safe VARCHAR(200) NOT NULL,
    mime_type VARCHAR(100) NOT NULL,
    size_bytes BIGINT NOT NULL,
    checksum VARCHAR(100) NOT NULL,
    version INT NOT NULL DEFAULT 1,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING_REVIEW',
    uploaded_by CHAR(36) NOT NULL,
    uploaded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    decided_by CHAR(36),
    decision_reason_code VARCHAR(60),
    decision_comment VARCHAR(255),
    decided_at TIMESTAMP NULL,
    INDEX idx_doc_application (application_id, status),
    INDEX idx_doc_status (status)
);

-- ===== approval_db (approval-service) =====
USE approval_db;
-- from V1__init.sql
CREATE TABLE recommendation (
    id CHAR(36) PRIMARY KEY,
    application_id CHAR(36) NOT NULL,
    actor_id CHAR(36) NOT NULL,
    recommendation VARCHAR(30) NOT NULL,
    comment VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_rec_application (application_id, created_at)
);

CREATE TABLE approval_decision (
    id CHAR(36) PRIMARY KEY,
    application_id CHAR(36) NOT NULL,
    decision VARCHAR(20) NOT NULL,
    actor_id CHAR(36) NOT NULL,
    approved_amount DECIMAL(15,2),
    approved_months INT,
    reason_code VARCHAR(60),
    comment_redacted VARCHAR(255),
    policy_version VARCHAR(40),
    decided_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_decision_application (application_id, decided_at)
);

-- ===== disbursement_db (disbursement-service) =====
USE disbursement_db;
-- from V1__init.sql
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

-- ===== loan_account_db (loan-account-service) =====
USE loan_account_db;
-- from V1__init.sql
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

-- ===== notification_db (notification-service) =====
USE notification_db;
-- from V1__init.sql
CREATE TABLE notification (
    id CHAR(36) PRIMARY KEY,
    user_id CHAR(36) NOT NULL,
    type VARCHAR(40) NOT NULL,
    title VARCHAR(150) NOT NULL,
    message VARCHAR(500) NOT NULL,
    read_flag BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_notification_user (user_id, created_at)
);

CREATE TABLE delivery_attempt (
    id CHAR(36) PRIMARY KEY,
    notification_id CHAR(36) NOT NULL,
    channel VARCHAR(20) NOT NULL,
    recipient VARCHAR(150),
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_delivery_notification (notification_id)
);

-- ===== audit_db (audit-service) =====
USE audit_db;
-- from V1__init.sql
CREATE TABLE audit_event (
    id CHAR(36) PRIMARY KEY,
    actor_id CHAR(36),
    action VARCHAR(60) NOT NULL,
    entity_type VARCHAR(60) NOT NULL,
    entity_id VARCHAR(60),
    correlation_id VARCHAR(60),
    outcome VARCHAR(20),
    metadata_redacted VARCHAR(1000),
    event_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_audit_entity (entity_id),
    INDEX idx_audit_entity_type (entity_type, event_time),
    INDEX idx_audit_time (event_time)
);
