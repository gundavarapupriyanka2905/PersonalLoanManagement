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
