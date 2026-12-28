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
