# Hospital Management System — Appointment API

Java 21 · Spring Boot · JPA · H2 · MySQL · Maven

A portfolio learning project focused on reusable appointment scheduling APIs and layered backend architecture. This is a fresh AI-assisted implementation for practice, not the supplied training institute code.

**Demo only:** no authentication is implemented. Use fictional identifiers only, run on localhost, and never use real patient records.

## Architecture
```mermaid
flowchart LR
    A[HTTP client] --> B[REST controller and DTOs]
    B --> C[Appointment service]
    C --> D[JPA repository]
    D --> E[(H2 or MySQL)]
    B --> F[Global exception handler]
```

## Implemented features
- Create, view, list, reschedule and cancel appointments.
- Validate future half-hour slots and request payloads.
- Database unique constraint prevents a double-booked provider and slot.
- Optimistic version checking for concurrent updates.
- Standard HTTP status codes and structured error responses.
- H2 in-memory demo database and optional MySQL profile.
- Integration tests for duplicate slots, invalid requests and missing records.

## Run locally
Requires Java 21 and Maven 3.9+.

```sh
mvn clean verify
mvn spring-boot:run
```

Default endpoint: http://localhost:8080/api/appointments

| Method | Path | Result |
|---|---|---|
| POST | /api/appointments | 201 Created |
| GET | /api/appointments | 200 List |
| GET | /api/appointments/{id} | 200 or 404 |
| PATCH | /api/appointments/{id} | 200 Rescheduled |
| DELETE | /api/appointments/{id} | 204 No Content |

### Sample booking
Use a future local date at a half-hour boundary, e.g. replace the sample date below.

```json
{
  "visitorCode": "DEMO-001",
  "providerCode": "PROVIDER-A",
  "slot": "2027-01-15T10:30:00"
}
```

Send that JSON with POST and Content-Type: application/json. Duplicate provider slots return 409 Conflict. PATCH accepts a JSON object containing a new slot.

### Optional MySQL
Create a local database called hospital_demo and a demo user. Set DB_URL, DB_USERNAME, DB_PASSWORD in your environment, then start with the mysql Spring profile. Never commit passwords. Default H2 data resets at application shutdown; use only disposable data.

## Interview discussion
- Constructor injection and layered architecture.
- DTO validation versus service-level business rules.
- Database uniqueness versus an in-memory check.
- Why PATCH differs from PUT.
- How RestControllerAdvice centralizes response errors.

## Next steps
Authentication with Spring Security, role-based authorization, richer patient/doctor entities, OpenAPI documentation and Docker. These are not implemented yet. No production deployment or real patient data is intended.
