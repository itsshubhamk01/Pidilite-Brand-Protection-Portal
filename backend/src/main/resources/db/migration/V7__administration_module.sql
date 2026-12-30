ALTER TABLE app_user ADD COLUMN IF NOT EXISTS last_login_date TIMESTAMP;

CREATE TABLE IF NOT EXISTS system_audit_log (
    id BIGSERIAL PRIMARY KEY,
    actor_id BIGINT REFERENCES app_user(id),
    action VARCHAR(80) NOT NULL,
    entity_type VARCHAR(80) NOT NULL,
    entity_id VARCHAR(120),
    summary TEXT NOT NULL,
    created_date TIMESTAMP NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_system_audit_created ON system_audit_log(created_date DESC);

CREATE TABLE IF NOT EXISTS system_setting (
    id BIGSERIAL PRIMARY KEY,
    category VARCHAR(40) NOT NULL,
    config_key VARCHAR(120) NOT NULL,
    config_value TEXT NOT NULL,
    secret BOOLEAN NOT NULL DEFAULT FALSE,
    description TEXT,
    updated_date TIMESTAMP NOT NULL DEFAULT now(),
    CONSTRAINT ux_system_setting_key UNIQUE(category, config_key)
);

CREATE TABLE IF NOT EXISTS master_data_item (
    id BIGSERIAL PRIMARY KEY,
    group_name VARCHAR(80) NOT NULL,
    code VARCHAR(80) NOT NULL,
    label VARCHAR(160) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    sort_order INT NOT NULL DEFAULT 0,
    CONSTRAINT ux_master_group_code UNIQUE(group_name, code)
);
CREATE INDEX IF NOT EXISTS idx_master_group ON master_data_item(group_name);

INSERT INTO system_setting(category,config_key,config_value,secret,description) VALUES
('SYSTEM','company.name','Pidilite Industries Limited',FALSE,'Enterprise display name'),
('SYSTEM','portal.name','Copycat & Counterfeit Case Management Portal',FALSE,'Portal display name'),
('SYSTEM','retention.days','2555',FALSE,'Default case/document retention target in days'),
('SYSTEM','max.upload.mb','25',FALSE,'Maximum single document upload size'),
('WORKFLOW','receive.sla.hours','24',FALSE,'Target time from submission to receiving'),
('WORKFLOW','rnd.sla.hours','72',FALSE,'Target R&D review turnaround'),
('WORKFLOW','action.sla.hours','48',FALSE,'Target action turnaround'),
('WORKFLOW','bypass.rnd.enabled','true',FALSE,'Allow admins to bypass R&D with mandatory reason'),
('INTEGRATION','entra.enabled','false',FALSE,'Enable Microsoft Entra ID / SSO integration in enterprise deployment'),
('INTEGRATION','entra.tenant.id','',TRUE,'Microsoft Entra tenant ID'),
('INTEGRATION','employee.api.enabled','true',FALSE,'Allow secured employee application API intake'),
('INTEGRATION','employee.api.base-url','https://employee-app.internal.example/api',FALSE,'Employee application integration base URL'),
('INTEGRATION','notifications.enabled','true',FALSE,'Enable notification processing'),
('INTEGRATION','document.scan.provider','',FALSE,'Malware scanning provider endpoint/name'),
('SECURITY','session.expiration.minutes','480',FALSE,'Application JWT/session lifetime in minutes'),
('SECURITY','password.min.length','12',FALSE,'Minimum production password length'),
('SECURITY','mfa.required','true',FALSE,'Require enterprise MFA when SSO is enabled')
ON CONFLICT(category,config_key) DO NOTHING;

INSERT INTO master_data_item(group_name,code,label,active,sort_order) VALUES
('CASE_CATEGORY','COPYCAT','Copycat',TRUE,10),
('CASE_CATEGORY','COUNTERFEIT','Counterfeit',TRUE,20),
('PRIORITY','LOW','Low',TRUE,10),
('PRIORITY','MEDIUM','Medium',TRUE,20),
('PRIORITY','HIGH','High',TRUE,30),
('PRIORITY','CRITICAL','Critical',TRUE,40),
('STAGE','RECEIVING','Receiving',TRUE,10),
('STAGE','RND','R&D Review',TRUE,20),
('STAGE','ACTION','Action & Closure',TRUE,30),
('SOURCE','PORTAL','Employee Portal',TRUE,10),
('SOURCE','API','Employee Application API',TRUE,20)
ON CONFLICT(group_name,code) DO NOTHING;
