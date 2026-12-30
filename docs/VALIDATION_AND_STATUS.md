# Implementation and verification status — v1.4

## Executed checks in this environment

- Vite production build: PASS (2512 modules transformed; bundle size warning ~835 KB, ~242 KB gzip). No frontend runtime/browser acceptance suite executed.
- Java parser: 103 source files parsed using Java 21 language level. Syntax check only, no type resolution.
- PostgreSQL-compatible PGlite: all Flyway V1–V12 SQL scripts executed in numeric order; fictional seed executed twice, exactly 25 case records. This is not a native PostgreSQL/JPA runtime test.
- Maven package: attempted with Maven 3.9.11 and JDK 21; blocked resolving Spring Boot parent POM by dependency-network access (connection/DNS error). No claim of backend compilation.
- Docker is unavailable in build environment. Full Docker startup, HTTP smoke, concurrent multi-user behavior, security and load testing remain pending.
- GitHub Actions CI is included but has not been run remotely. No repository push or cloud deployment performed.

## Feature scope

| Area | Implementation in candidate |
|---|---|
| Brand, theme | Existing layout retained; new name, footer, night mode and DB preference. Visual QA still pending. |
| Dashboard, cases | Authorized shared query filter, pagination, drill-down cards/status, search, archived list/restore. |
| Intake | Backend category authorization; optional multi-file intake, explicit one-hour DB draft (file contents not retained as draft), basic duplicate warning based on visible matching title. |
| Data | PostgreSQL migrations; idempotent 25 fictional demo cases with representative related records. |
| Reports | Filtered metrics and export, clickable month/category links; CSV, Excel-compatible SpreadsheetML XML, basic ASCII paginated PDF. Not native XLSX. |
| Notification / live | Existing stored notifications with safe DTO, administrator routing, authenticated SSE refresh and 15s fallback for registry/dashboard/reports/notifications/DB explorer. Single-instance event service; verify in staging. |
| Assistant | Rules-based authorized counts and static guidance; no external LLM. |
| Users/access | Clickable user cards, profile and password change, active user/role check on each local JWT request, existing admin password reset. No email-based recovery. |
| Master data | Existing CRUD and per-record audited changes; seed/legacy records do not have full creator metadata; case workflow details remain case-level. |
| Workflow | Existing lifecycle, R&D review and governance preserved; separate assignee directory and selected permission/approval fixes. Requires end-to-end QA of every transition. |
| Audit | Existing audited case actions and system history, master data history. Not a formally immutable external audit store. |
| Delegation | New assignment routing to active same-role delegates during configured period; existing work is not automatically transferred/reclaimed at expiry. |
| Documents | Signature/type validation, size limit, storage, checksums, versioning and preview/download. Scan status PENDING; no AV provider. Do not ingest untrusted real files until scanning and quarantine policy are implemented. |
| Integrations | Existing intake and transaction log, configuration UI; external Entra/SMTP/Teams/LLM/antivirus services not provisioned. |
| Deploy/backup | Local and separate production Compose, HTTPS proxy, CI, backup script; no real hosting or scheduled backup enabled. |

## Before real internal production use

- Complete backend compilation and run local CI smoke; use actual PostgreSQL 16, build Docker images, browser-test each role, permission endpoint, workflow step and data persistence. Test draft expiration, document uploads and backups/restores.
- Perform security, load and accessibility review. Add approved anti-malware scanning and quarantine, identity/SSO or MFA, rate limiting and password-recovery delivery. Review JWT storage/session revocation, data retention, cross-role data leaks and operational settings. 
- The proposed additional scope is not fully finished: automatic ongoing backup scheduling/offsite retention, native XLSX, true enterprise email/Teams, full SLA escalation policy, bulk operations, full duplicate matching, per-module exhaustive click testing, automatic delegation handback, distributed realtime and external AI remain work/configuration. 
- Authorize branding and data processing with the organization. Deploy only to staging with fictional data first, then approve release and configure production credentials.
