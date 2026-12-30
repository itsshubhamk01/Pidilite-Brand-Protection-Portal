-- ============================================================
-- Copycat & Counterfeit Case Management Portal - initial schema
-- ============================================================

CREATE TABLE app_user (
    id              BIGSERIAL PRIMARY KEY,
    employee_id     VARCHAR(64)  NOT NULL UNIQUE,
    full_name       VARCHAR(150) NOT NULL,
    email           VARCHAR(150) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    role            VARCHAR(30)  NOT NULL, -- SUPER_ADMIN, COPYCAT_ADMIN, COUNTERFEIT_ADMIN, RND, VIEWER
    active          BOOLEAN      NOT NULL DEFAULT TRUE,
    created_date    TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE TABLE case_record (
    id                      BIGSERIAL PRIMARY KEY,
    case_code               VARCHAR(30)  NOT NULL UNIQUE,      -- e.g. CC-2026-000125
    category                VARCHAR(20)  NOT NULL,             -- COPYCAT, COUNTERFEIT
    original_category       VARCHAR(20)  NOT NULL,             -- preserved even after transfer
    source                  VARCHAR(20)  NOT NULL,             -- PORTAL, API
    external_reference_id   VARCHAR(100),
    api_correlation_id      VARCHAR(100),
    requester_id            BIGINT       NOT NULL REFERENCES app_user(id),
    title                   VARCHAR(200) NOT NULL,
    description             TEXT,
    priority                VARCHAR(10)  NOT NULL DEFAULT 'MEDIUM',
    status                  VARCHAR(30)  NOT NULL DEFAULT 'SUBMITTED',
    current_owner_id        BIGINT       REFERENCES app_user(id),
    current_queue           VARCHAR(30)  NOT NULL,             -- COPYCAT_ADMIN, COUNTERFEIT_ADMIN, RND
    rejection_reason        TEXT,
    bypass_reason           TEXT,
    transfer_reason         TEXT,
    created_date            TIMESTAMP    NOT NULL DEFAULT now(),
    updated_date            TIMESTAMP    NOT NULL DEFAULT now(),
    closed_date             TIMESTAMP
);

CREATE TABLE case_comment (
    id              BIGSERIAL PRIMARY KEY,
    case_id         BIGINT       NOT NULL REFERENCES case_record(id) ON DELETE CASCADE,
    author_id       BIGINT       NOT NULL REFERENCES app_user(id),
    stage           VARCHAR(20)  NOT NULL, -- RECEIVING, RND, ACTION
    body            TEXT         NOT NULL,
    created_date    TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE TABLE case_document (
    id                  BIGSERIAL PRIMARY KEY,
    case_id             BIGINT       NOT NULL REFERENCES case_record(id) ON DELETE CASCADE,
    uploaded_by_id      BIGINT       NOT NULL REFERENCES app_user(id),
    stage               VARCHAR(20)  NOT NULL, -- RECEIVING, RND, ACTION
    document_type       VARCHAR(50),
    file_name           VARCHAR(255) NOT NULL,
    storage_location    VARCHAR(500) NOT NULL,
    version             INT          NOT NULL DEFAULT 1,
    upload_date         TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE TABLE audit_log (
    id              BIGSERIAL PRIMARY KEY,
    case_id         BIGINT       NOT NULL REFERENCES case_record(id) ON DELETE CASCADE,
    actor_id        BIGINT       REFERENCES app_user(id),
    action          VARCHAR(60)  NOT NULL,  -- CREATED, TRANSFERRED, CLOSED, REJECTED, RND_ASSIGNED, ...
    field_name      VARCHAR(60),
    old_value       TEXT,
    new_value       TEXT,
    stage           VARCHAR(20),
    created_date    TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE INDEX idx_case_status ON case_record(status);
CREATE INDEX idx_case_category ON case_record(category);
CREATE INDEX idx_case_owner ON case_record(current_owner_id);
CREATE INDEX idx_case_requester ON case_record(requester_id);
CREATE INDEX idx_audit_case ON audit_log(case_id);
CREATE INDEX idx_comment_case ON case_comment(case_id);
CREATE INDEX idx_document_case ON case_document(case_id);

-- Seed a Super Admin so the app is usable on first boot.
-- Password below is bcrypt for "ChangeMe123!" - rotate immediately in real use.
INSERT INTO app_user (employee_id, full_name, email, password_hash, role)
VALUES ('EMP-0001', 'System Administrator', 'admin@example.com',
        '$2a$10$kOsHqP0qXUXQDII.4qx4Xud2EwzSWAdQU0p9HYPRNcBC7d7Q/Xnw2', 'SUPER_ADMIN');
