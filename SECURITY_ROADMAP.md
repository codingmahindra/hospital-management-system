# Security and production-readiness roadmap

**Scope:** This is a completed planning artifact for the local, fictional-data portfolio project. It is not a security certification, deployment approval, or claim that the controls below are implemented.

## Current demonstrable controls

- BCrypt-encoded passwords, two distinct environment-provided demo credentials, and a Base64-encoded signing secret of at least 32 decoded bytes.
- Signed HS256 bearer tokens (30-minute lifetime), issuer and timestamp validation; stateless Spring Security configuration.
- Role-based API permissions: scheduler can read/write; reader can only read; anonymous protected requests are rejected.
- Validated request DTOs, domain checks, conflict handling for duplicate appointment slots, and Maven integration tests.
- Docker build and local smoke test in GitHub Actions.

## Risks and prioritized work

| Priority | Gap | Proposed design | Acceptance evidence |
|---|---|---|---|
| P0 | Shared demo accounts | Persistent identity or an organization-approved identity provider; unique accounts and explicit role assignments | Account lifecycle and disabled-account tests; no default credentials |
| P0 | Broad role-only access | Record-level authorization in services and scoped repository queries; define permissions for each user/resource relationship | Cross-account reads/writes denied, including reports; positive and negative tests |
| P0 | HTTP local demo | HTTPS at the production edge; define trusted proxy boundaries; secure transport for database as well | Independent deployment review; HTTP and certificate configuration verified |
| P0 | Secret lifecycle | Managed secret storage, scoped access, key rotation, token revocation strategy, and audience verification | Rotation rehearsal, expired/wrong issuer/wrong audience and tampered-token tests |
| P0 | Unbounded login attempts | Rate limiting with a shared, bounded store and appropriate username/IP dimensions; trusted proxy configuration | Load tests, rate-limit response tests, and tests against account-lockout abuse |
| P1 | Insufficient audit trail | Structured audit events for login, access, booking and changes; redact secrets and clinical data | Audit event tests, restricted access and retention review |
| P1 | Schema creation and logical references | Versioned migrations; database foreign keys and integrity constraints; safe backup and rollback rehearsal | Migration tests against the target database, integrity tests, restore rehearsal |
| P1 | In-memory filtering | Scoped, paginated database queries; indexes and request size limits | Pagination and authorization regression tests; representative load tests |
| P1 | Dependency and container maintenance | Dependency review, vulnerability scanning, pinning/reviewing build inputs, and periodic updates | Tracked triage, CI evidence, documented remediation decisions |
| P1 | Operations and privacy | Define monitoring, incident response, data minimization and deletion policies | Operational runbook, independent review and approved retention policy |

P0 is a release blocker. P1 is required before any real patient or clinical use, subject to independent review and applicable obligations.

## Verification matrix

Existing automated coverage includes anonymous access, reader write denial, wrong password, duplicate appointment slot, request validation, missing records, directory registration/update, missing directory references, report filtering, dashboard/report access boundaries, tampered-token rejection and invalid report filters.

Before any deployment with sensitive data, add and pass:
- expired and malformed tokens; incorrect issuer/audience;
- disabled account and role-change behavior;
- cross-account/direct-object access and report scoping;
- concurrency and transaction integrity;
- rate-limiting abuse cases and audit redaction;
- migration/rollback, backup/restore and target-database integration;
- load testing, deployment configuration review and independent penetration testing.

## Release gate

1. Scope, data inventory and threat model approved.
2. Controls implemented and reviewed; automated checks complete.
3. Deployment and recovery rehearsal complete.
4. Relevant privacy/security requirements independently assessed.
5. Named owner approves release and incident response.

Until those gates pass, keep this application a local fictional-data demo. No real patient records, clinical files, passwords, API keys or production configuration in the public repository.
