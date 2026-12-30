# Process / SRS implementation map

## Process coverage
The supplied process is implemented as one reusable workflow engine shared by Copycat and Counterfeit, rather than eight separate technical workflows. The eight business paths are: Direct Close, Reject, Send to R&D, and Bypass R&D / Action for each category. Cross-category transfer retains `originalCategory`, records the transfer reason, and writes audit history.

## Role coverage
- SUPER_ADMIN: governance, users, master data, workflow configuration, integrations, audit logs, system settings, all cases/reports.
- COPYCAT_ADMIN: Copycat queue operations.
- COUNTERFEIT_ADMIN: Counterfeit queue operations.
- RND: only assigned R&D cases.
- VIEWER: own submitted cases.

## Administration console
- `/admin/users`: all users, search, role/category view, status, last login, create, edit, activate/deactivate, password reset and role assignment.
- `/admin/master-data`: case category, priority, stage, source and other configurable values.
- `/admin/workflow`: SLA and workflow switches.
- `/admin/integrations`: Entra ID, employee API, notifications and document scanning settings.
- `/admin/audit`: administrative/system audit history.
- `/admin/settings`: system name, retention and upload/security settings.

## Document stages
Documents are supported at Receiving, R&D and Action stages, with version metadata persisted.

## Audit
Case changes use the case audit log; user/configuration administration uses a dedicated append-only system audit log.

## Enterprise integration boundaries
The implementation does not embed live corporate credentials. Microsoft Entra ID, integration endpoints, secret values, malware scanning and managed storage are deployment-time configuration concerns.
