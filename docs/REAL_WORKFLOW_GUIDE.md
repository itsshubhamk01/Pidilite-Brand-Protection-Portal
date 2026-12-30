# Realistic Local Workflow Guide

This build is designed as a local, persistent reference system for the approved Copycat & Counterfeit process.

## End-to-end flow

Employee signs in → Report a case → chooses Copycat or Counterfeit → enters report details and initial evidence → Case ID is generated → notification is created for the correct admin queue → Copycat Admin or Counterfeit Admin receives the case → Receive → Triage → Claim/Assign → choose Direct Close, Reject, Send to R&D or Bypass R&D.

R&D flow: Admin sends the case to a selected R&D reviewer → R&D Assigned → Start Review → record Findings / Recommendation / Quality Outcome / Comments → upload R&D evidence → Return assessment to Admin → Admin sees the full R&D history → Action → action outcome is recorded → Close.

Requester clarification: Admin starts REQUESTER_CLARIFICATION / INTAKE_DEFICIENCY / REPRESENTATION → case changes to the appropriate Pending Requester state → employee receives a portal notification → employee replies from the case page and/or uploads supplementary Receiving evidence → the controlled sub-flow is resolved and the case returns to its previous stage.

Every case keeps the requester, owner, queue, classification, status, comments, documents, R&D cycles, action attempts, SLA timers, approvals, related cases and audit history in PostgreSQL. Uploaded files are kept in the persistent Docker document volume.

## Visibility

- Employee / Requester: only their own cases and requester-visible content.
- Copycat Admin: all Copycat category cases, including cases temporarily in R&D or controlled sub-flows.
- Counterfeit Admin: all Counterfeit category cases, including cases temporarily in R&D or controlled sub-flows.
- R&D: assigned R&D cases only.
- Super Admin: all cases and administration.

## Local demo accounts

All use `ChangeMe123!`.

- Employee: viewer@example.com
- Copycat Admin: copycat.admin@example.com
- Counterfeit Admin: counterfeit.admin@example.com
- R&D: rnd@example.com
- Super Admin: admin@example.com

## Data persistence

`caseportal-postgres` stores business data. `caseportal-documents` stores uploaded evidence. Use `docker compose down` to stop services without destroying local data. Use `docker compose down -v` only for a complete local reset.

## Enterprise integrations

Microsoft Entra ID, Teams/email, enterprise document storage, malware scanning, BI and API gateway integrations remain configurable deployment dependencies as defined by the approved scope. The local build provides the internal interfaces and local behavior without claiming enterprise tenant connectivity.
