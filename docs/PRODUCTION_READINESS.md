# Production Readiness Checklist

This repository is an industrial-ready application baseline, not a production certification. Before go-live, complete the organization's infrastructure and security controls.

## Required before enterprise go-live

- Configure Microsoft Entra ID and validate OAuth2/OIDC claims and role mapping.
- Replace all demo credentials and local JWT secret with enterprise secrets.
- Use a managed PostgreSQL service with backups, restore testing, encryption and HA as required.
- Move uploads to approved object storage and enable malware/antivirus scanning.
- Add centralized logs, metrics, distributed tracing and alerting.
- Put APIs behind the organization's API gateway / WAF / load balancer.
- Add CI/CD with dependency, SAST, container and secret scanning.
- Add integration/end-to-end tests, especially all workflow transitions and RBAC combinations.
- Configure data retention, legal hold and deletion/anonymization policies.
- Complete accessibility and security testing.
- Integrate outbound email/Teams notifications and audit export as required.
- Replace the controlled local chatbot with an approved permission-aware LLM service if generative AI is required.
