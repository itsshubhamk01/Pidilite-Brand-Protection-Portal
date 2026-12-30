CREATE TABLE IF NOT EXISTS case_rnd_review (
    id BIGSERIAL PRIMARY KEY,
    case_id BIGINT NOT NULL REFERENCES case_record(id),
    reviewer_id BIGINT NOT NULL REFERENCES app_user(id),
    cycle_number INT NOT NULL DEFAULT 1,
    review_status VARCHAR(40) NOT NULL DEFAULT 'IN_REVIEW',
    findings TEXT,
    recommendation TEXT,
    quality_outcome VARCHAR(120),
    comments TEXT,
    started_date TIMESTAMP NOT NULL DEFAULT now(),
    returned_date TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_case_rnd_review_case_cycle ON case_rnd_review(case_id, cycle_number DESC);

CREATE TABLE IF NOT EXISTS case_action (
    id BIGSERIAL PRIMARY KEY,
    case_id BIGINT NOT NULL REFERENCES case_record(id),
    performed_by_id BIGINT NOT NULL REFERENCES app_user(id),
    attempt_number INT NOT NULL DEFAULT 1,
    action_type VARCHAR(100) NOT NULL,
    action_status VARCHAR(50) NOT NULL,
    outcome TEXT,
    notes TEXT,
    performed_date TIMESTAMP NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_case_action_case_date ON case_action(case_id, performed_date DESC);

ALTER TABLE case_record ADD COLUMN IF NOT EXISTS rnd_review_status VARCHAR(40);
ALTER TABLE case_record ADD COLUMN IF NOT EXISTS rnd_reviewed_date TIMESTAMP;
ALTER TABLE case_record ADD COLUMN IF NOT EXISTS rnd_findings TEXT;
ALTER TABLE case_record ADD COLUMN IF NOT EXISTS rnd_recommendation TEXT;
ALTER TABLE case_record ADD COLUMN IF NOT EXISTS action_outcome TEXT;
ALTER TABLE case_record ADD COLUMN IF NOT EXISTS action_completed_date TIMESTAMP;
ALTER TABLE case_record_aud ADD COLUMN IF NOT EXISTS rnd_review_status VARCHAR(40);
ALTER TABLE case_record_aud ADD COLUMN IF NOT EXISTS rnd_reviewed_date TIMESTAMP;
ALTER TABLE case_record_aud ADD COLUMN IF NOT EXISTS rnd_findings TEXT;
ALTER TABLE case_record_aud ADD COLUMN IF NOT EXISTS rnd_recommendation TEXT;
ALTER TABLE case_record_aud ADD COLUMN IF NOT EXISTS action_outcome TEXT;
ALTER TABLE case_record_aud ADD COLUMN IF NOT EXISTS action_completed_date TIMESTAMP;
