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
