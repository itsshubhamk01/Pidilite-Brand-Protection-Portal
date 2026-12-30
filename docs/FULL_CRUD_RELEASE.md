# Premium Full CRUD Release

## User management
- Search by name, employee ID and email
- Filter by role and status
- Create account with role and status
- Edit account and role
- Activate/deactivate
- Remove access (soft delete)
- Reset password
- View account profile
- CSV export

## Case management
- Create case
- Optional initial evidence attachment
- Search/filter registry
- Edit submitted/received cases
- All eight operational transitions
- Category transfer with mandatory reason
- R&D assignment/review/return
- Bypass R&D with mandatory reason
- Archive case instead of destructive delete
- Full audit trail

## Documents
- Upload at Receiving / R&D / Action
- Version tracking
- Download
- Delete with audit event

## Comments
- Add
- Edit
- Delete with authorization

## Administration
- Master data create/edit/deactivate
- Workflow settings create/edit/delete
- Integration settings create/edit/delete
- System settings create/edit/delete
- Administrative audit log

## Notifications
- List
- Mark read
- Delete

## Reports
- Total/open/closed/rejected/R&D metrics
- Category distribution
- Status distribution
- Monthly trends
- Source distribution
- Admin distribution
- R&D distribution
- CSV export

## Enterprise safety model
- User records are soft-removed to preserve historical references.
- Cases are archived instead of physically deleted.
- Every sensitive business operation emits an audit event.
- Production deployment should replace seeded demo credentials with Microsoft Entra ID/OIDC and external secret management.

## v1.3 data visibility
- Super Admin Database Explorer
- Live persisted PostgreSQL table counts
- Table row search and paging
- Row-level JSON inspection
- CSV export of visible database rows
- Password hashes and secret setting values masked
- Read-only raw data view to avoid bypassing workflow/audit controls
