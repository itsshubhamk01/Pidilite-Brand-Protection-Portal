-- Keep evidence bytes outside the document metadata table for efficient lists.
CREATE TABLE IF NOT EXISTS case_document_content (
    document_id BIGINT PRIMARY KEY REFERENCES case_document(id) ON DELETE CASCADE,
    content BYTEA NOT NULL
);
