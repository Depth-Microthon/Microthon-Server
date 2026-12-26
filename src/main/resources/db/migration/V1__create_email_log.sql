
CREATE TABLE email_log (
    id BIGINT NOT NULL AUTO_INCREMENT,
    recipient_user_id BIGINT NULL,
    recipient_email VARCHAR(64) NOT NULL,
    type VARCHAR(30) NOT NULL,
    contest_id BIGINT NULL,
    dedup_key VARCHAR(200) NOT NULL,
    sent_at DATETIME(6) NOT NULL,
    succeeded BOOLEAN NOT NULL,
    retry_count INT NOT NULL DEFAULT 0,

    PRIMARY KEY (id),

    CONSTRAINT uk_email_log_dedup_key
        UNIQUE (dedup_key),

    INDEX idx_email_log_retry
        (succeeded, retry_count, sent_at)
);
