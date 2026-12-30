CREATE TABLE IF NOT EXISTS notification (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES app_user(id),
    case_id BIGINT REFERENCES case_record(id),
    event_type VARCHAR(80) NOT NULL,
    message TEXT NOT NULL,
    read_flag BOOLEAN NOT NULL DEFAULT FALSE,
    created_date TIMESTAMP NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_notification_user_created ON notification(user_id, created_date DESC);

-- Known-good local demo hash for ChangeMe123!. Production deployments should
-- disable seeded credentials and use Microsoft Entra ID / enterprise SSO.
UPDATE app_user
SET password_hash = '$2a$10$kOsHqP0qXUXQDII.4qx4Xud2EwzSWAdQU0p9HYPRNcBC7d7Q/Xnw2'
WHERE email = 'admin@example.com';
