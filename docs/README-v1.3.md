# Copycat & Counterfeit Case Registry — Premium Full Stack Reference

A premium, enterprise-style case management portal based on the supplied Process Note / SRS / Architecture.

## Stack

- Frontend: React 19, Vite, Tailwind CSS, Recharts, Axios, Lucide
- Backend: Java 21, Spring Boot 3.3, Spring Data JPA, Hibernate Envers, Flyway, JWT
- Database: PostgreSQL 16
- Runtime: Docker Compose + Nginx

## Included business capabilities

### Workspace
- Secure local login with role-based access
- Dashboard and live operational KPIs
- Case registry with search/filter
- Case creation with optional initial evidence upload
- Copycat / Counterfeit classification and routing
- Reusable workflow engine with the validated lifecycle and governed sub-flow catalogue
- R&D assignment, review and return
- R&D bypass with mandatory reason
- Cross-category transfer with audit history
- Case amendment for allowed lifecycle states
- Safe archive operation for admin users
- Comments: visibility-controlled, versioned/amendable timeline with soft removal
- Documents: upload/version/download with integrity hash, scan state, classification and soft removal at Receiving, R&D and Action stages
- Immutable-style business audit history
- Notifications: read/delete
- Reports with role-scoped status/category/month/source/admin/R&D distributions and Excel/CSV/PDF export
- Permission-aware AI assistant boundary

### Administration
- Users: list/search/filter/create/edit/activate/deactivate/remove access/reset password/export CSV
- Master Data: create/edit/activate/deactivate/export
- Workflow Configuration: create/edit/delete settings
- Integrations: create/edit/delete settings
- Audit Logs
- System Settings: create/edit/delete settings

## Delete semantics

The system deliberately uses **soft removal** for users and master-data values so historical references and auditability remain intact. Cases are archived rather than physically deleted. Documents and comments use soft removal so original records remain recoverable and auditable.

## Start locally with Docker

1. Copy environment template:

```powershell
Copy-Item .env.example .env
```

2. Start the complete stack:

```powershell
docker compose up --build -d
```

3. Check services:

```powershell
docker compose ps
```

4. Open the UI:

http://localhost:8088

5. Backend health:

http://localhost:8080/actuator/health

6. Swagger:

http://localhost:8080/swagger-ui.html

## Fresh local reset

This deletes the local PostgreSQL data and uploaded-document volume.

```powershell
docker compose down -v
docker compose up --build -d
```

## Demo credentials

All demo accounts use `ChangeMe123!`.

- admin@example.com — SUPER_ADMIN
- copycat.admin@example.com — COPYCAT_ADMIN
- counterfeit.admin@example.com — COUNTERFEIT_ADMIN
- rnd@example.com — RND
- viewer@example.com — VIEWER

## Detailed-scope implementation notes

See `docs/REQUIREMENTS_IMPLEMENTATION.md` for the v1.1 traceability matrix and enterprise dependency notes.

## Production deployment notes

This repository is a production-oriented reference implementation, not a claim of enterprise certification. Before production deployment, configure the optional Microsoft Entra issuer and enterprise role provisioning, move document storage to enterprise object storage, connect a real malware scanner, externalise secrets, configure Graph/Teams/email, API gateway/webhooks, observability, BI and retention/legal-hold enforcement, harden headers/rate limits, and complete organisation-specific security/network approvals.

## Pidilite-inspired enterprise theme

The interface uses the supplied Pidilite logo and a restrained blue / yellow / teal visual system inspired by Pidilite's public corporate presence. It is an internal/reference implementation and is not an official Pidilite website or product.

## Priority-wise access model

- P0 · Critical — Super Admin — full case, administration, reporting and audit control
- P1 · Operational — Copycat / Counterfeit Admin — category-scoped operational actions
- P2 · Specialist — R&D — assigned R&D cases only
- P3 · Requester — Viewer — own submitted cases only

The priority is derived from the server-side role and shown in the Users & Access Control screen.

## Realistic end-to-end demo flow

1. Sign in as `viewer@example.com` to behave as an employee/requester.
2. Open **Report a case**, choose **Copycat** or **Counterfeit**, enter the report details and attach evidence.
3. The portal creates a unique Case ID and writes the case to PostgreSQL. The correct category admin queue receives an in-portal notification.
4. Sign in as the matching admin. The **Case registry** shows the full category workload, including cases currently assigned to R&D or waiting on a controlled sub-flow.
5. Admin can **Receive → Triage → Claim/Assign → Direct Close / Reject / Send to R&D / Bypass R&D**.
6. For R&D, the selected R&D reviewer sees the case in their own queue, can start the review, record structured findings/recommendation/quality outcome, upload technical evidence and return the assessment to the admin.
7. The admin receives the returned case, can review the complete R&D history, record an action outcome, upload action evidence and close the case.
8. If clarification is required, the admin starts a controlled requester clarification. The employee sees the request on their case page, can respond and upload supplementary evidence, and the case returns to the previous stage.
9. The **Journey**, **Comments**, **Documents**, **R&D Review**, **Actions**, **Governance** and **Audit trail** tabs provide the complete case record and accountability view.

All case workflow records, comments, documents, R&D review cycles, action attempts, approvals, SLA timers, notifications and audit entries are persisted. The database and uploaded-document volumes survive `docker compose down` and are reset only by `docker compose down -v`.

## v1.3 working-data verification

Super Admins now have **Administration → Database Explorer**. It shows live persisted PostgreSQL rows for the approved application tables, with paging, search, row JSON inspection and CSV export. Password hashes and secret setting values are masked.

Use the application UI for create/edit/transition operations so workflow validation and audit events are preserved. The database explorer is intentionally read-only and is not an arbitrary SQL console.

Admins can also use **Report a case** for controlled test/on-behalf-of scenarios, while employees retain the normal self-service report flow.
