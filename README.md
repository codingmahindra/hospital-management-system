# Hospital Management System — Secure Appointment API

Java 21 · Spring Boot · Spring Security · JWT · JPA · H2/MySQL · OpenAPI · Docker

A portfolio learning project focused on appointment scheduling, layered backend architecture and secure API access. A fresh AI-assisted implementation for practice, not a republished training institute project.

> **Local demo only.** Use fictional identifiers. This project is not a clinical system, does not process real patient data, and is not production-ready.

## Architecture

```mermaid
flowchart LR
    A[Client] --> B[JWT security filter]
    B --> C[REST controller and DTOs]
    C --> D[Appointment service]
    D --> E[JPA repository]
    E --> F[(H2 or MySQL)]
    C --> G[Global exception handler]
```

## Features
- Create, list, view, reschedule and cancel appointments.
- Request validation and database uniqueness to prevent duplicate provider slots.
- Optimistic concurrency control with JPA.
- BCrypt password encoding and signed, expiring JWTs.
- Stateless authorization: scheduler can read/write; reader can only read.
- Swagger UI, structured HTTP errors and environment-based configuration.
- Six API integration test scenarios and GitHub Actions Maven verification.
- Multi-stage Docker build, non-root runtime.

## Quick start — Windows PowerShell

Requires Java 21 and Maven 3.9+. Before launch, set two distinct demo passwords, minimum 12 characters, and a random 32-byte signing key. These values stay local; never commit them.

```powershell
$env:DEMO_SCHEDULER_PASSWORD = Read-Host "Set a local scheduler password"
$env:DEMO_READER_PASSWORD = Read-Host "Set a different local reader password"
$key = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($key)
$rng.Dispose()
$env:JWT_SECRET = [Convert]::ToBase64String($key)
mvn clean verify
mvn spring-boot:run
```

Open http://localhost:8080/swagger-ui.html. The default server listens only on loopback.

### Authentication and endpoints

| Method | Path | Access |
|---|---|---|
| POST | /api/auth/token | Sign in with local credentials |
| GET | /api/appointments | Reader or scheduler |
| GET | /api/appointments/{id} | Reader or scheduler |
| POST | /api/appointments | Scheduler |
| PATCH | /api/appointments/{id} | Scheduler |
| DELETE | /api/appointments/{id} | Scheduler |

1. In Swagger, call POST /api/auth/token with username scheduler or reader and the corresponding local password.
2. Copy the returned accessToken into Swagger's Authorize dialog (Bearer scheme). Tokens expire after 30 minutes.
3. For a booking, use a future local date on the hour or half-hour and fictional codes.

```json
{
  "visitorCode": "DEMO-001",
  "providerCode": "PROVIDER-A",
  "slot": "2027-01-15T10:30:00"
}
```

Replace the example date with a future date. PATCH accepts an object containing a new slot. Duplicate provider slots return 409 Conflict. Invalid input returns 400; missing records return 404; anonymous access returns 401; insufficient role returns 403.

### MySQL option

Create a disposable local database hospital_demo and user. Set DB_URL, DB_USERNAME, DB_PASSWORD, then set SPRING_PROFILES_ACTIVE=mysql. H2 is the default for zero external database setup; its data disappears on process shutdown.

### Docker

After setting the three security environment variables in the current shell:

```powershell
docker build -t hospital-api .
docker run --rm -p 127.0.0.1:8080:8080 -e DEMO_SCHEDULER_PASSWORD -e DEMO_READER_PASSWORD -e JWT_SECRET hospital-api
```

The Dockerfile runs Maven verification during build. Runtime binds inside the container, but the port mapping exposes it only on your machine.

## Interview discussion

- Request flow: security filter, DispatcherServlet, controller, service, repository, database.
- Authentication vs authorization, stateless requests and JWT expiration.
- DTO validation versus business rules; why database uniqueness matters.
- GET, POST, PATCH, DELETE; status codes; RestControllerAdvice.
- Why BCrypt, environment configuration, and tests are important.

## Scope and limitations

Accounts are local configured demo users, not a full user registration database. Patient/doctor codes are fictional identifiers, not medical records. There is no MFA, refresh-token rotation, revocation, rate limiting, audit trail, TLS termination, report storage or clinical workflow. Do not deploy publicly. CI status can be checked on the Actions tab; Docker execution has not been validated locally.
