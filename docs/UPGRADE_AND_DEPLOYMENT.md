# Upgrade, GitHub and cloud deployment

## Back up the running v1.3 instance first

Use PowerShell in the existing project. Preserve the .env file securely; never put it in Git.
```powershell
New-Item -ItemType Directory -Force backups | Out-Null
docker exec case-portal-db sh -c 'pg_dump -U "$POSTGRES_USER" -d "$POSTGRES_DB" -Fc -f /tmp/bpp-before-upgrade.dump'
docker cp case-portal-db:/tmp/bpp-before-upgrade.dump ./backups/bpp-before-upgrade.dump
docker cp case-portal-backend:/app/uploaded-documents ./backups/uploaded-documents
```
In a maintenance window stop application writes while taking a coordinated DB/evidence backup. Verify that both backups can be restored in an isolated test instance. Keep originals and old source. Extract v1.4 into a separate folder; copy the original .env into the new folder. The original project name shown in the user's Docker logs is copycat_counterfeit_premium. Run the upgrade from the new folder with that name to preserve volumes:
```powershell
docker compose -p copycat_counterfeit_premium up --build -d
docker compose -p copycat_counterfeit_premium ps
docker compose -p copycat_counterfeit_premium logs --tail=100 backend
Invoke-RestMethod http://localhost:8080/actuator/health
start http://localhost:8088
```
Flyway V12 adds only preferences and drafts. Existing V1–V11 migrations remain byte-for-byte unchanged. Sample cases are separately inserted only when DEMO_DATA=true.

## Private GitHub repository

Create a private empty repository after verifying organizational authorization. Before pushing, review git status and remove unauthorized files, credentials, real evidence and real case data. The ZIP contains no database dump or actual records.
```powershell
git init
git add .
git status
git diff --cached --stat
git commit -m "Upgrade brand protection portal v1.4"
git branch -M main
git remote add origin https://github.com/YOUR-ACCOUNT/brand-protection-portal.git
git push -u origin main
```
If your repo already exists, clone it, copy the source without .git, and commit on a feature branch. CI runs Maven tests, Vite build, Docker Compose and smoke tests. A green build is a baseline, not a security certification.

## Cloud: single Linux server + Docker Compose + HTTPS

Provision an approved Linux host with Docker Compose and a domain you control. Use a fresh database or migrate authorized records after successful staging tests. Point DNS to the server. Restrict SSH access; allow TCP 80 and 443. Backend and DB have no published ports in production compose. Only HTTPS proxy is public-facing. Consider VPN or private network / identity-aware access for an internal corporate portal.

```bash
git clone https://github.com/YOUR-ACCOUNT/brand-protection-portal.git
cd brand-protection-portal
cp .env.production.example .env.production
chmod 600 .env.production
# edit .env.production; set PORTAL_DOMAIN and distinct strong secrets:
# openssl rand -hex 32 (separately for each key)
docker compose --env-file .env.production -f compose.production.yml config --quiet
docker compose --env-file .env.production -f compose.production.yml up --build -d
docker compose --env-file .env.production -f compose.production.yml ps
docker compose --env-file .env.production -f compose.production.yml logs --tail=100 backend
```
Caddy obtains TLS if DNS and inbound network access are correct. Login with the dedicated bootstrap admin, not demo credentials. Change initial password, restrict access, validate account provisioning, confirm demo accounts disabled. Keep bootstrap identity stable; startup does not reset an existing admin password. Never pass secrets in GitHub Actions logs. Do not use production compose against a local demo volume.
For subsequent release rollouts back up, pull the approved release and rebuild. An automatic production release workflow is intentionally not configured because host, secret manager, approval policy and domain were not provided.

## Backup / operations
`scripts/backup.sh` saves a PostgreSQL dump and evidence archive. Schedule it outside business hours, e.g. via approved cron or a backup service, after defining retention, encryption and offsite storage. It is not pre-scheduled. Coordinate snapshots for consistent DB/evidence restore, test recovery. Monitor disk, TLS, DB, CPU, API latency, error rates, and audit activity. Add centralized log storage and monitoring as appropriate.

## Tests
```powershell
cd frontend
npm ci
npm run build
cd ../backend
mvn clean test
cd ..
docker compose up --build -d
python scripts/smoke-test.py
```
Smoke tests create and archive one fictional case in local demo only. Never target a service containing real business data.
