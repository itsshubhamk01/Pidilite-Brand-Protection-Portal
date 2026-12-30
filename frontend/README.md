# Copycat & Counterfeit Case Portal — Frontend

React 19 + Vite + Tailwind. Talks to the Spring Boot backend over REST.

## Run locally

```bash
npm install
cp .env.example .env      # point at your backend, defaults to localhost:8080
npm run dev
```

## Design notes

Visual identity is built around the "case file" idea rather than a generic
SaaS dashboard: a deep ink sidebar, a stamped monospace case-code tag
(`CC-2026-000125`), and status badges styled like registry seals. Source
Serif 4 carries headings (official/ledger feel), IBM Plex Sans carries
body text, IBM Plex Mono carries case codes, timestamps, and data labels.

## Structure

- `src/api/` — thin axios wrappers per resource (auth, cases)
- `src/context/AuthContext.jsx` — login state, JWT storage
- `src/components/` — shared UI (AppShell, StatusBadge, CategoryTag)
- `src/pages/` — one file per route (Login, Dashboard, Case list/detail, Create case)

## What's implemented

- Login (JWT), role-aware navigation
- Dashboard with live stats + charts from `/api/reports/dashboard`
- Case list scoped by the caller's role (server-enforced)
- Case detail: overview, comments, document upload, full audit trail
- All 8 admin workflow actions + R&D review/return, gated by role in the UI
  (and re-enforced server-side regardless of what the UI shows)

## Next steps if you extend this

- Replace `window.prompt` action inputs with proper modals
- Add an admin screen to manage users/roles (`/api/admin/users` endpoint
  doesn't exist yet server-side either — natural next feature to build)
- Add the RBAC-scoped AI chatbot panel described in the SRS
