# Copycat & Counterfeit Case Portal — Backend

Spring Boot 3 / Java 21 backend implementing the SRS: case intake, category
classification & routing, an 8-flow workflow engine (Direct Close / Reject /
Send-to-R&D / Bypass-R&D, per category), RBAC, full audit trail, document
versioning, and dashboard reporting.

## Run locally

```bash
docker compose up -d          # starts Postgres on :5432
mvn spring-boot:run           # starts the API on :8080
```

> This sandbox environment can't reach Maven Central, so dependencies
> haven't been downloaded/compiled here — but a machine with normal
> internet access will build this with a plain `mvn clean install`.

Swagger UI: `http://localhost:8080/swagger-ui.html`

## Demo login

A Super Admin is seeded on first boot:

- email: `admin@example.com`
- password: `ChangeMe123!`

Create additional users (Copycat Admin, Counterfeit Admin, R&D, Viewer)
directly in `app_user` for now — a `/api/admin/users` management endpoint
is a natural next addition.

## Architecture notes

- **RBAC**: `CaseAccessService` is the single source of truth for who can
  see/act on a case. Method-level `@PreAuthorize` gates by role; case-level
  ownership is checked inside the service layer.
- **Workflow engine**: `WorkflowEngine` holds the state-transition table as
  data (not branching `if/else`), so adding a 9th flow later doesn't touch
  the service layer.
- **Audit trail**: two layers — Hibernate Envers versions every field
  change on `CaseRecord` automatically; `AuditLog` stores the
  human-readable "who did what" history the UI and a future AI assistant
  read from.
- **SSO**: local email/password login stands in for Microsoft Entra ID SSO
  during development. Swap `AuthController`/`AuthService` for an OAuth2
  resource-server config validating Entra ID tokens in production — the
  RBAC and JWT-issuing logic downstream stays identical.
- **Documents**: stored to local disk behind `DocumentService`; swap the
  body of `upload()` for an S3/MinIO client for production.
