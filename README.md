# Hospital Management System | Spring Boot REST API

[![Java 21 Maven CI](https://github.com/codingmahindra/hospital-management-system/actions/workflows/maven.yml/badge.svg)](https://github.com/codingmahindra/hospital-management-system/actions)

**Project resources:** [Verified end-to-end demo](https://github.com/codingmahindra/hospital-management-system/actions/runs/51954330229) · [Development roadmap](https://github.com/users/codingmahindra/projects/1) · [Interview walkthrough](INTERVIEW_WALKTHROUGH.md) · [Security and production-readiness plan](SECURITY_ROADMAP.md)


A Java backend portfolio learning project for registering fictional patient and doctor profiles, scheduling appointments, and reviewing appointment activity. This is an original AI-assisted practice implementation inspired by hospital-management learning requirements, not a production hospital system.

## Features

- Patient and doctor directory: create, list, look up and update fictional profiles.
- Appointment scheduling: book, list, look up, reschedule and cancel; registered codes and future half-hour slots required; duplicate provider slots rejected.
- Reporting: filtered appointment counts, doctor breakdown and schedule by date and upcoming/past timing.
- Local browser dashboard at `/dashboard`, with JWT login and report filters.
- REST API, input validation, centralized error handling and layered architecture.
- Spring Security, BCrypt, JWT bearer authorization and separate scheduler/reader permissions.
- Spring Data JPA with H2 for local development; optional MySQL profile.
- Swagger/OpenAPI, integration tests, Docker and GitHub Actions build verification.

## Architecture

```mermaid
flowchart LR
    A[Browser / API client] --> B[Spring Security]
    B --> C[REST controllers]
    C --> D[Service layer]
    D --> E[JPA repositories]
    E --> F[(H2 / MySQL)]
```

## Run locally

Prerequisites: Java 21 and Maven. In PowerShell, set temporary demonstration credentials (do not commit passwords):

```powershell
$env:DEMO_SCHEDULER_PASSWORD = Read-Host "Scheduler demo password"
$env:DEMO_READER_PASSWORD = Read-Host "Reader demo password"
$key = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($key)
$env:JWT_SECRET = [Convert]::ToBase64String($key)
$rng.Dispose()
mvn clean verify
mvn spring-boot:run
```

- API documentation: http://localhost:8080/swagger-ui.html
- Appointment dashboard: http://localhost:8080/dashboard
- Demo data is intentionally not seeded: use fictional codes and labels only.

## Try the API

1. Send POST `/api/auth/token` with `{"username":"scheduler","password":"YOUR_LOCAL_PASSWORD"}`.
2. Copy the returned access token into Swagger Authorize (Bearer token).
3. Register a fictional patient using POST `/api/appointments/directory/patients`:

```json
{"code":"DEMO-001","displayName":"Demo patient"}
```

4. Register a fictional doctor using POST `/api/appointments/directory/doctors`:

```json
{"code":"PROVIDER-A","displayName":"Demo doctor","specialty":"General"}
```

5. Book an appointment with POST `/api/appointments`. Choose a future date and a time on the hour or half-hour:

```json
{"visitorCode":"DEMO-001","providerCode":"PROVIDER-A","slot":"2030-01-15T10:30:00"}
```

6. Open the dashboard and log in with either demo role, or GET `/api/appointments/reports?providerCode=PROVIDER-A&timing=upcoming`.

| Method | Route | Purpose |
|---|---|---|
| POST | /api/auth/token | Obtain bearer token |
| GET / POST | /api/appointments/directory/patients | List / register patients |
| GET / PATCH | /api/appointments/directory/patients/{code} | Read / update patient |
| GET / POST | /api/appointments/directory/doctors | List / register doctors |
| GET / PATCH | /api/appointments/directory/doctors/{code} | Read / update doctor |
| GET / POST | /api/appointments | List / book appointments |
| GET / PATCH / DELETE | /api/appointments/{id} | Look up / reschedule / cancel |
| GET | /api/appointments/reports | Filter counts and schedule |

Scheduler: read and write. Reader: read-only. All data endpoints require a token.

## Quality and limitations

Integration tests exercise authorization, validation, duplicate slots, directory operations and report filtering. GitHub Actions checks the Maven build and container image. See the Actions tab for actual results.

This is a local demonstration: no real patient records, medical files, public deployment, production identity management, or compliance claims. Appointment references are validated directory codes rather than database foreign keys. Reporting loads the demo schedule in memory; production systems would need paginated queries, migrations, persistent identity, appropriate access controls, audit trails, rate limiting and a deployment security review.

## Interview topics

DispatcherServlet routing, RestController vs Controller, dependency injection, service/repository responsibilities, transaction boundaries, validation, exception handlers, REST semantics, JWT authentication, role authorization, database uniqueness constraints, and integration testing.
