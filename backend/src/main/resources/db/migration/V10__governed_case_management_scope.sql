ALTER TABLE case_record ADD COLUMN IF NOT EXISTS subcategory VARCHAR(160);
ALTER TABLE case_record ADD COLUMN IF NOT EXISTS issue_type VARCHAR(160);
ALTER TABLE case_record ADD COLUMN IF NOT EXISTS product VARCHAR(160);
ALTER TABLE case_record ADD COLUMN IF NOT EXISTS brand VARCHAR(160);
ALTER TABLE case_record ADD COLUMN IF NOT EXISTS location VARCHAR(200);
ALTER TABLE case_record ADD COLUMN IF NOT EXISTS confidentiality VARCHAR(40) NOT NULL DEFAULT 'INTERNAL';
ALTER TABLE case_record ADD COLUMN IF NOT EXISTS priority_reason TEXT;
ALTER TABLE case_record ADD COLUMN IF NOT EXISTS priority_overridden BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE case_record ADD COLUMN IF NOT EXISTS acknowledged_date TIMESTAMP;
ALTER TABLE case_record ADD COLUMN IF NOT EXISTS sla_due_date TIMESTAMP;
ALTER TABLE case_record ADD COLUMN IF NOT EXISTS last_sla_warning_date TIMESTAMP;
ALTER TABLE case_record ADD COLUMN IF NOT EXISTS metadata_json TEXT;
ALTER TABLE case_record_aud ADD COLUMN IF NOT EXISTS subcategory VARCHAR(160);
ALTER TABLE case_record_aud ADD COLUMN IF NOT EXISTS issue_type VARCHAR(160);
ALTER TABLE case_record_aud ADD COLUMN IF NOT EXISTS product VARCHAR(160);
ALTER TABLE case_record_aud ADD COLUMN IF NOT EXISTS brand VARCHAR(160);
ALTER TABLE case_record_aud ADD COLUMN IF NOT EXISTS location VARCHAR(200);
ALTER TABLE case_record_aud ADD COLUMN IF NOT EXISTS confidentiality VARCHAR(40);
ALTER TABLE case_record_aud ADD COLUMN IF NOT EXISTS priority_reason TEXT;
ALTER TABLE case_record_aud ADD COLUMN IF NOT EXISTS priority_overridden BOOLEAN;
ALTER TABLE case_record_aud ADD COLUMN IF NOT EXISTS acknowledged_date TIMESTAMP;
ALTER TABLE case_record_aud ADD COLUMN IF NOT EXISTS sla_due_date TIMESTAMP;
ALTER TABLE case_record_aud ADD COLUMN IF NOT EXISTS last_sla_warning_date TIMESTAMP;
ALTER TABLE case_record_aud ADD COLUMN IF NOT EXISTS metadata_json TEXT;

ALTER TABLE case_comment ADD COLUMN IF NOT EXISTS visibility VARCHAR(40) NOT NULL DEFAULT 'INTERNAL';
ALTER TABLE case_comment ADD COLUMN IF NOT EXISTS amended_from_id BIGINT;
ALTER TABLE case_comment ADD COLUMN IF NOT EXISTS amendment_reason TEXT;
ALTER TABLE case_comment ADD COLUMN IF NOT EXISTS version_number INT NOT NULL DEFAULT 1;
ALTER TABLE case_comment ADD COLUMN IF NOT EXISTS deleted_flag BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE case_document ADD COLUMN IF NOT EXISTS confidentiality VARCHAR(40) NOT NULL DEFAULT 'INTERNAL';
ALTER TABLE case_document ADD COLUMN IF NOT EXISTS classification VARCHAR(80);
ALTER TABLE case_document ADD COLUMN IF NOT EXISTS checksum VARCHAR(128);
ALTER TABLE case_document ADD COLUMN IF NOT EXISTS scan_status VARCHAR(20) NOT NULL DEFAULT 'PENDING';
ALTER TABLE case_document ADD COLUMN IF NOT EXISTS removed_flag BOOLEAN NOT NULL DEFAULT FALSE;

CREATE TABLE IF NOT EXISTS case_subflow (
 id BIGSERIAL PRIMARY KEY, case_id BIGINT NOT NULL REFERENCES case_record(id), type VARCHAR(60) NOT NULL, state VARCHAR(30) NOT NULL,
 reason TEXT, previous_status VARCHAR(50), target_status VARCHAR(50), deadline TIMESTAMP, expected_resume_date TIMESTAMP,
 owner_id BIGINT REFERENCES app_user(id), cycle_number INT, attempt_number INT, created_date TIMESTAMP NOT NULL DEFAULT now(), updated_date TIMESTAMP NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_case_subflow_case ON case_subflow(case_id,created_date DESC);
CREATE TABLE IF NOT EXISTS case_approval (
 id BIGSERIAL PRIMARY KEY, case_id BIGINT NOT NULL REFERENCES case_record(id), approver_id BIGINT NOT NULL REFERENCES app_user(id), level INT NOT NULL,
 decision VARCHAR(40) NOT NULL, comments TEXT, due_date TIMESTAMP, decided_date TIMESTAMP, created_date TIMESTAMP NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_case_approval_case ON case_approval(case_id,level);
CREATE TABLE IF NOT EXISTS sla_timer (
 id BIGSERIAL PRIMARY KEY, case_id BIGINT NOT NULL REFERENCES case_record(id), timer_type VARCHAR(80) NOT NULL, started_date TIMESTAMP,
 due_date TIMESTAMP, paused BOOLEAN NOT NULL DEFAULT FALSE, pause_reason TEXT, warning_sent BOOLEAN NOT NULL DEFAULT FALSE,
 breached BOOLEAN NOT NULL DEFAULT FALSE, resumed_date TIMESTAMP
);
CREATE TABLE IF NOT EXISTS related_case (
 id BIGSERIAL PRIMARY KEY, case_id BIGINT NOT NULL REFERENCES case_record(id), related_case_id BIGINT NOT NULL REFERENCES case_record(id), relation_type VARCHAR(60) NOT NULL, created_date TIMESTAMP NOT NULL DEFAULT now(),
 CONSTRAINT ux_related_pair UNIQUE(case_id,related_case_id,relation_type)
);
CREATE TABLE IF NOT EXISTS delegation (
 id BIGSERIAL PRIMARY KEY, from_user_id BIGINT NOT NULL REFERENCES app_user(id), to_user_id BIGINT NOT NULL REFERENCES app_user(id), category VARCHAR(30), start_date TIMESTAMP NOT NULL, end_date TIMESTAMP NOT NULL, reason TEXT, active BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE TABLE IF NOT EXISTS integration_transaction (
 id BIGSERIAL PRIMARY KEY, system_name VARCHAR(120) NOT NULL, correlation_id VARCHAR(120), event_type VARCHAR(120) NOT NULL, status VARCHAR(30) NOT NULL,
 payload TEXT, error_message TEXT, created_date TIMESTAMP NOT NULL DEFAULT now()
);
ALTER TABLE notification ADD COLUMN IF NOT EXISTS channel VARCHAR(20) NOT NULL DEFAULT 'PORTAL';
ALTER TABLE notification ADD COLUMN IF NOT EXISTS delivery_status VARCHAR(30) NOT NULL DEFAULT 'DELIVERED';
ALTER TABLE notification ADD COLUMN IF NOT EXISTS retry_count INT NOT NULL DEFAULT 0;
ALTER TABLE notification ADD COLUMN IF NOT EXISTS correlation_id VARCHAR(120);

INSERT INTO system_setting(category,config_key,config_value,secret,description) VALUES
('WORKFLOW','closure.evidence.required','false',FALSE,'Require at least one evidence document before closure'),
('WORKFLOW','approval.high.priority.required','false',FALSE,'Require approval for HIGH priority closure'),
('WORKFLOW','approval.critical.priority.required','true',FALSE,'Require approval for CRITICAL priority closure')
ON CONFLICT(category,config_key) DO NOTHING;

ALTER TABLE case_record ADD COLUMN IF NOT EXISTS backup_owner_id BIGINT REFERENCES app_user(id);
ALTER TABLE case_record ADD COLUMN IF NOT EXISTS master_case_id BIGINT REFERENCES case_record(id);
ALTER TABLE case_record ADD COLUMN IF NOT EXISTS parent_investigation_id VARCHAR(120);
ALTER TABLE case_record ADD COLUMN IF NOT EXISTS case_cluster_id VARCHAR(120);
ALTER TABLE case_record ADD COLUMN IF NOT EXISTS retention_until TIMESTAMP;
ALTER TABLE case_record ADD COLUMN IF NOT EXISTS legal_hold BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE case_record_aud ADD COLUMN IF NOT EXISTS backup_owner_id BIGINT;
ALTER TABLE case_record_aud ADD COLUMN IF NOT EXISTS master_case_id BIGINT;
ALTER TABLE case_record_aud ADD COLUMN IF NOT EXISTS parent_investigation_id VARCHAR(120);
ALTER TABLE case_record_aud ADD COLUMN IF NOT EXISTS case_cluster_id VARCHAR(120);
ALTER TABLE case_record_aud ADD COLUMN IF NOT EXISTS retention_until TIMESTAMP;
ALTER TABLE case_record_aud ADD COLUMN IF NOT EXISTS legal_hold BOOLEAN;
ALTER TABLE case_record ALTER COLUMN status TYPE VARCHAR(60);
ALTER TABLE case_record_aud ALTER COLUMN status TYPE VARCHAR(60);
