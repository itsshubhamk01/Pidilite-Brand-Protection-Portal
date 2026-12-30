# v1.1 Requirements Checklist

Source: `Copycat & Counterfeit Case Management Portal - Detailed Scope`, Version 1.1, 09 September 2026.

| ID | Status | Implementation note |
|---|---|---|
| FR-01 | Implemented/configurable | Local JWT retained; optional Microsoft Entra resource-server validation added. |
| FR-02 | Implemented | Portal intake, validation, metadata and evidence upload. |
| FR-03 | Implemented | Idempotent API intake plus API-key protected `/api/intake/v1/cases`. |
| FR-04 | Implemented | Copycat/Counterfeit + configurable metadata fields. |
| FR-05 | Implemented | Priority levels, reason/override fields and admin controls. |
| FR-06 | Implemented | Category queue routing. |
| FR-07 | Implemented | Claim, manual assignment and rule-based assignment. |
| FR-08 | Implemented | Category transfer preserves Case ID and existing records. |
| FR-09 | Implemented/configurable | Closure validation + configurable evidence/approval gates. |
| FR-10 | Implemented | Mandatory rejection reason and audited status transition. |
| FR-11 | Implemented | R&D assignment to authorized reviewer. |
| FR-12 | Implemented | R&D review status/findings/comments/evidence. |
| FR-13 | Implemented | R&D return preserves history and restores admin owner when available. |
| FR-14 | Implemented/configurable | Bypass reason; approval framework available. |
| FR-15 | Implemented | Action stage and closure outcome validation. |
| FR-16 | Implemented | Visibility-controlled, versioned and soft-removable comment timeline. |
| FR-17 | Implemented | Stage-based versioning, checksum, scan state and soft removal. |
| FR-18 | Framework implemented | Portal notifications, channel/delivery/retry fields; Email/Teams endpoints remain deployment integration dependencies. |
| FR-19 | Implemented | Configurable timers + hourly warning/breach evaluation. |
| FR-20 | Implemented | Approval records, levels, decisions, deadlines and audit. |
| FR-21 | Implemented | Own-case access plus withdrawal/reopen/appeal controls. |
| FR-22 | Implemented | Server-side query + category/status filtering. |
| FR-23 | Implemented | Role-scoped dashboard and reporting. |
| FR-24 | Implemented | Excel-readable `.xls`, CSV and PDF exports with export audit. |
| FR-25 | Implemented | Envers + business audit + system export/governance audit. |
| FR-26 | Implemented in controlled phase model | Permission-aware assistant remains rule/service-layer bounded; no unrestricted DB access or autonomous decisions. |
| FR-27 | Framework implemented | API intake and integration transaction/event ledger; enterprise gateway/webhook endpoints are deployment-specific. |
| FR-28 | Implemented/configurable data model | Retention date and legal-hold fields are present; enterprise disposal job/policy remains environment governance. |
| FR-29 | Implemented | Existing system settings/master data plus new workflow controls. |
| FR-30 | Implemented | Existing administration plus delegation/absence management. |
| FR-31 | Implemented | Generic governed sub-flow catalogue + requester actions. |
| FR-32 | Implemented | Duplicate-review sub-flow and non-destructive related-case links. |
| FR-33 | Implemented | Withdrawal, cancellation, reopen, appeal and amendment sub-flow records. |
| FR-34 | Implemented | R&D reclassification/recommendation/review-cycle sub-flow records. |
| FR-35 | Implemented | Transfer-pending/on-hold/action-exception/delegation/backup-owner model. |
| FR-36 | Implemented | Closure blocks on open sub-flows and configurable evidence/approval requirements. |

## Scope boundaries kept explicit

The source scope excludes legal proceedings, physical investigations, external-party access unless approved, native mobile applications, unapproved email/social intake, autonomous AI decisions, replacement of identity/BI/document platforms, large historical migration, unrelated infrastructure upgrades and multilingual support unless separately approved.
