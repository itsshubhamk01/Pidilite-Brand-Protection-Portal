-- Envers revision sequence alignment for Hibernate 6 + PostgreSQL
-- Hibernate validates/uses revinfo_seq for DefaultRevisionEntity.
CREATE SEQUENCE IF NOT EXISTS revinfo_seq START WITH 1 INCREMENT BY 50;

DO $$
DECLARE
  next_rev BIGINT;
BEGIN
  SELECT COALESCE(MAX(rev), 0) + 1 INTO next_rev FROM revinfo;
  IF next_rev > 1 THEN
    PERFORM setval('revinfo_seq', next_rev, false);
  END IF;
END $$;

ALTER SEQUENCE revinfo_seq INCREMENT BY 50;
ALTER TABLE revinfo ALTER COLUMN rev SET DEFAULT nextval('revinfo_seq');
ALTER SEQUENCE revinfo_seq OWNED BY revinfo.rev;
