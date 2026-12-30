# Full Feature Matrix

## Core process
- Employee Portal / survey intake
- Secured employee-application API intake
- Copycat / Counterfeit classification
- Category-specific admin routing
- Cross-category transfer without losing original classification
- Direct close
- Reject with mandatory reason
- Send to R&D
- R&D review and return
- Bypass R&D with mandatory reason
- Final action / closure
- Comments and status history
- Documents at Receiving, R&D and Action stages
- Case-level audit

## Administration (Super Admin only)
- All Users
- Search/filter by name, email, employee ID, role and status
- Create user
- Edit user
- Activate/deactivate
- Reset password
- Assign/change role
- Last login visibility
- Master Data management
- Workflow Configuration
- Integration Configuration
- Audit Logs
- System Settings

## Reports / AI
- Dashboard KPIs
- Case status/category charts
- Report CSV export
- Notifications
- Permission-aware AI Assistant boundary

## Enterprise hardening boundaries
- Microsoft Entra ID / OIDC configuration boundary
- Secret configuration via environment variables / secrets manager
- API idempotency using correlation ID
- Local Docker persistence volumes
- Nginx single-origin API proxy for local Docker use
- Flyway versioned database migrations
- Actuator health/metrics endpoints
- OpenAPI/Swagger
