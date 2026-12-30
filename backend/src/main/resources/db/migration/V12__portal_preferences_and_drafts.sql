CREATE TABLE IF NOT EXISTS portal_preference (
 user_id BIGINT PRIMARY KEY REFERENCES app_user(id) ON DELETE CASCADE,
 theme VARCHAR(10) NOT NULL DEFAULT 'light' CHECK(theme IN ('light','dark'))
);
CREATE TABLE IF NOT EXISTS case_draft (
 user_id BIGINT PRIMARY KEY REFERENCES app_user(id) ON DELETE CASCADE,
 payload TEXT NOT NULL, expires_at TIMESTAMP NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_case_draft_expiry ON case_draft(expires_at);
