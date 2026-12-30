# Priority-wise access model

## Access hierarchy

| Priority | Role | Access scope | High-risk operations |
|---|---|---|---|
| P0 · Critical | Super Admin | All cases + administration | User management, workflow/config, audit, reports, overrides |
| P1 · Operational | Copycat Admin | Copycat queue and Copycat cases | Receive, reject, R&D, bypass, action, transfer |
| P1 · Operational | Counterfeit Admin | Counterfeit queue and Counterfeit cases | Receive, reject, R&D, bypass, action, transfer |
| P2 · Specialist | R&D | Assigned R&D cases only | Findings, R&D documents, review/return |
| P3 · Requester | Viewer | Own submitted cases only | Submit and view permitted information |

The backend remains authoritative; UI visibility is a convenience layer only.
