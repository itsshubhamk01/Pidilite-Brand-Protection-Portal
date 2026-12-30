-- Production hardening migration
-- 1) Align Hibernate Envers revision sequence allocation with Hibernate 6 defaults.
-- 2) Make external API correlation IDs safely idempotent when supplied.

DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM pg_class WHERE relname = 'revinfo_seq' AND relkind = 'S') THEN
        ALTER SEQUENCE revinfo_seq INCREMENT BY 50;
    END IF;
END $$;

CREATE UNIQUE INDEX IF NOT EXISTS ux_case_api_correlation_id
    ON case_record(api_correlation_id)
    WHERE api_correlation_id IS NOT NULL;
