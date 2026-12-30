-- ============================================================
-- Hibernate Envers tables. Required because spring.jpa.hibernate.ddl-auto
-- is 'validate' (never auto-generate schema against a real database) -
-- Envers' own revision tables need the same explicit, versioned migration
-- discipline as the rest of the schema.
-- ============================================================

CREATE TABLE revinfo (
    rev         SERIAL PRIMARY KEY,
    revtstmp    BIGINT
);

CREATE TABLE case_record_aud (
    id                      BIGINT       NOT NULL,
    rev                     INT          NOT NULL REFERENCES revinfo(rev),
    revtype                 SMALLINT,
    case_code               VARCHAR(30),
    category                VARCHAR(20),
    original_category       VARCHAR(20),
    source                  VARCHAR(20),
    external_reference_id   VARCHAR(100),
    api_correlation_id      VARCHAR(100),
    requester_id            BIGINT,
    title                   VARCHAR(200),
    description             TEXT,
    priority                VARCHAR(10),
    status                  VARCHAR(30),
    current_owner_id        BIGINT,
    current_queue           VARCHAR(30),
    rejection_reason        TEXT,
    bypass_reason           TEXT,
    transfer_reason         TEXT,
    created_date            TIMESTAMP,
    updated_date            TIMESTAMP,
    closed_date             TIMESTAMP,
    PRIMARY KEY (id, rev)
);
