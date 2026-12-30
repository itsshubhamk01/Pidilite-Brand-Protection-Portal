# Pidilite Brand Protection Portal — v1.4 development release

Developed by Shubham Kadam.

An upgrade of the uploaded v1.3 React/Vite + Java 21 Spring Boot + PostgreSQL application. The existing page layout, visual language, navigation, role model and Flyway V1–V11 history are preserved. This is a deployment candidate, not a certified production release.

## Run locally (Windows PowerShell)

Extract the ZIP. From its root in VS Code, keep your existing .env if upgrading and start Docker Desktop.

```powershell
if (!(Test-Path .env)) { Copy-Item .env.example .env }
docker compose up --build -d
docker compose ps
Invoke-RestMethod http://localhost:8080/actuator/health
start http://localhost:8088
```

For an existing v1.3 Docker project use the original compose project name **copycat_counterfeit_premium** to preserve container/volume identity. If using a new folder:
```powershell
docker compose -p copycat_counterfeit_premium up --build -d
```
Back up the database and uploaded evidence before migration. Do not delete Docker volumes and do not use `docker compose down -v`. Do not overwrite an existing .env with example passwords. Stop conflicting stacks before using a different compose project name. See docs/UPGRADE_AND_DEPLOYMENT.md.

Local URLs: frontend http://localhost:8088 ; backend http://localhost:8080 ; Swagger http://localhost:8080/swagger-ui/index.html.
Vite development mode: `cd frontend; npm ci; npm run dev` (backend must be running). Docker frontend uses same-origin /api, not a hardcoded localhost backend.

## Local demo accounts

Password: **ChangeMe123!** (for fictional local demo only; not exposed on the login screen). Existing DB accounts may have a different password.

| Email | Role |
|---|---|
| admin@example.com | Super Admin |
| copycat.admin@example.com | Copycat Admin |
| counterfeit.admin@example.com | Counterfeit Admin |
| rnd@example.com | R&D |
| viewer@example.com | Requester |

Default local DEMO_DATA=true creates 25 explicitly fictional sample cases, with selected audit, notifications, approvals, review, action, and SLA records. Seed is idempotent by demo case code. Set DEMO_DATA=false before starting a non-demo database. Do not use the demo database as the production database.

## Major changes

- Persistent light/dark account preference and profile/password-change screen.
- Role-aware filtering, server pagination, case metrics, chart/report drill-downs and filtered exports.
- Server-persisted drafts (one hour after explicit save) and multiple PDF/PNG/JPEG attachments on intake.
- User-scoped authenticated server-sent refresh events with periodic fallback. No case information is contained in the events.
- Corrected role-scoped live-data assistant (rules-based, not an LLM).
- Category operator assignment directory, archive restore, active delegation routing for new assignments, SLA notifications, master-data change history.
- CI smoke checks and separate production Docker Compose with persistent volumes, Caddy HTTPS reverse proxy and required secrets. Backup script included for scheduling.

## Verification and limitations

See docs/VALIDATION_AND_STATUS.md for evidence and outstanding work. Frontend production build succeeded in the development environment; all SQL migrations and repeated sample seeding passed on a PostgreSQL-compatible PGlite test database. Java source syntax parsed successfully. Full Maven compilation, native PostgreSQL + Spring Boot runtime integration, Docker build and security/load tests were not completed in this environment. Run the CI pipeline and smoke tests locally before any real-data deployment.

No actual hosting, domain, GitHub push, external email/Teams, enterprise SSO, cloud LLM, anti-malware provider or offsite backup service was enabled by this release. Never expose this candidate to real business data until security and acceptance testing succeeds.
