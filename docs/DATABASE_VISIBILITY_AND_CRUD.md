# Database Visibility & Full Working Model

The portal now includes a Super Admin Database Explorer at `/admin/database`.

It is a read-only, audit-safe view of persisted PostgreSQL data across the application's approved tables. Password hashes and secret configuration values are masked.

Business records are still created/edited through the governed application UI so workflow rules, validation and audit events are preserved. The explorer is not an arbitrary SQL console.

The explorer supports table selection, row search, paging, CSV export and row-level JSON inspection. This makes it possible to verify exactly what the application persisted after creating a report, adding comments, uploading documents, assigning R&D, recording actions, approvals, SLA timers, notifications, integrations and audit events.
