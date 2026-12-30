# Detailed Scope v1.1 — Implementation Traceability

The existing project remains the base application. This change set adds the governed case-management capabilities requested in `Copycat & Counterfeit Case Management Portal | Detailed Scope`, version 1.1 dated 09 September 2026.

## Preserved foundation

- React/Vite/Tailwind frontend and existing Pidilite visual language.
- Java 21 / Spring Boot / JPA / Flyway / PostgreSQL backend.
- Existing JWT local development authentication and role model.
- Existing case pages, navigation, reports, assistant, administration and APIs.
- Existing Copycat/Counterfeit reusable workflow architecture.

## Implemented changes

| Scope | Implementation |
|---|---|
| Classification metadata | Subcategory, issue type, product, brand, location, confidentiality and configurable metadata JSON on cases. |
| Lifecycle | Added TRIAGED and ASSIGNED states/actions while preserving existing four business paths. |
| Governance catalogue | Added reusable CaseSubflow records covering clarification, non-response, duplicate review, intake deficiency, withdrawal, reopen, appeal, R&D recommendation/reclassification/cycles, transfer, hold, approval, action exception, closure validation, amendment, cancellation, representation and delegation. |
| Requester self-service | Own-case withdrawal, reopen and appeal requests with controlled status records. Requester comment/document visibility is filtered. |
| Comments | Visibility classes, versioning, amendment reason and soft deletion; original timeline records remain recoverable. |
| Documents | SHA-256 integrity hash, scan status, classification/confidentiality and soft removal; prior versions remain stored. |
| SLA | Five timer types, configurable initial targets from system settings, hourly warning/breach evaluation and portal notification events. |
| Approvals | Single/multi-level approval records with decisions, due dates and human decision enforcement. |
| Related cases | Non-destructive related-case links for clusters/parent investigations. |
| Search | Server-side query across case ID, title, description, requester and key metadata, plus category/status filters. |
| Reporting | Role-scoped dashboard metrics plus Excel-readable SpreadsheetML `.xls`, CSV and PDF exports. |
| Notifications | Portal notification framework with channel, delivery status, retry count and correlation ID fields. |
| Entra ID | Optional OAuth2 resource-server validation against configured Microsoft Entra issuer; local JWT remains available for development. |
| Audit | Existing Envers + business audit retained and extended with governance events. |
| Retention/security fields | Retention date and legal-hold fields added to the case model for governed lifecycle controls. |
| UI | Existing pages are retained; new metadata, governance, requester actions, integrity and export controls are integrated into the same design language. |

## Validated process-flow coverage

PF-01 through PF-20 are represented by the reusable `CaseSubflow` model and controlled status catalogue. The implementation deliberately avoids eight separate technical workflows and keeps category as case data, matching the scope's reusable workflow-engine principle.

## Important enterprise dependencies

The scope identifies Microsoft Entra ID, API gateway, employee applications, email/Teams, document storage, BI, monitoring and event/webhook services as governed enterprise integrations. The code provides configuration points and local transaction/notification records, while actual tenant credentials, Graph/Teams endpoints, approved gateway URLs, enterprise storage, malware scanner and BI workspace must be supplied by the deployment environment.

Likewise, numerical NFR targets remain configurable because the scope states that final availability, response-time, throughput, concurrency, file-size, RTO/RPO and retention targets are to be agreed during detailed design.
