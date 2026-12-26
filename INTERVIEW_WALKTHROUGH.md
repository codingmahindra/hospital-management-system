# Hospital Management System — Interview walkthrough

This guide explains the implementation in this repository, an original AI-assisted Java/Spring Boot portfolio learning project. Use it to prepare, then demonstrate the actual project and describe only the work you can explain.

## 60-second introduction

“I built my understanding of Java backend development through a hospital appointment management portfolio project. The application uses Spring Boot REST controllers, a service layer for business rules, Spring Data JPA repositories, and H2 for the local demo, with an optional MySQL configuration. It supports fictional patient and doctor directories, appointment scheduling and filtering reports. Spring Security uses BCrypt for password verification and signed JWT bearer tokens for role-based authorization. I use integration tests and a GitHub Actions Maven and Docker workflow to verify changes. The project is a learning demo, not a production hospital deployment.”

## 1. End-to-end request flow

Example: POST /api/appointments with registered visitorCode, providerCode and a future slot.
1. Client sends JSON and Authorization: Bearer <token>.
2. Spring Security filter chain validates the JWT and verifies scheduler permission before controller invocation.
3. DispatcherServlet and handler mapping route the request to AppointmentController.
4. RequestBody maps JSON into a Java DTO; Valid checks validation annotations.
5. AppointmentService validates the future half-hour slot and DirectoryService checks the patient/doctor codes.
6. AppointmentRepository saves the entity via Spring Data JPA; JPA/Hibernate writes to the database.
7. Controller returns HTTP 201 for creation; response is serialized as JSON.
8. Invalid or conflicting input is handled centrally; security failures can be returned before controller execution.

Memory trick: **F-C-S-R-D** — Filter, Controller, Service, Repository, Database. Response returns in the reverse direction.

## 2. Core annotations and questions

| Annotation | Answer you can say |
|---|---|
| @SpringBootApplication | Combines SpringBootConfiguration, EnableAutoConfiguration and ComponentScan. |
| @RestController | Controller plus ResponseBody; returns response data rather than a view name by default. |
| @RequestMapping / @GetMapping / @PostMapping | Map HTTP paths and methods to controller methods. |
| @RequestBody | Converts the incoming request body to a Java object through message converters. |
| @PathVariable / @RequestParam | Reads values from the URL path / query string. |
| @Valid | Triggers bean validation of the request DTO. |
| @Service | Identifies business-logic components for Spring component scanning. |
| @Transactional | Defines transaction boundaries; successful work commits, rollback follows the configured rules. |
| @Entity / @Id | Map a Java class and its identifier to JPA persistence. |
| @RestControllerAdvice / @ExceptionHandler | Centralizes controller exception-to-response mapping. |
| @Configuration / @Bean | Declares explicit Spring-managed configuration and bean factories. |
| @SpringBootTest / @AutoConfigureMockMvc | Loads the application and configures MockMvc for integration tests. |

## 3. Authentication and authorization

**Authentication** asks who the caller is. **Authorization** asks what the caller can do.

- POST /api/auth/token receives username/password; AuthenticationManager verifies the credentials using the configured user details service and BCrypt password encoder.
- AuthController issues an HS256 signed JWT with issuer, subject, issuance/expiry time and roles. The expiry is 1,800 seconds (30 minutes).
- Every protected request carries the bearer token. The resource server validates signature and token claims; the roles claim becomes Spring Security authorities.
- Scheduler can read/write appointments and directory data. Reader can read only.
- BCrypt is a one-way password hash. JWT is a signed token, not a password hash or encryption mechanism.
- Stateless means each request carries its required authentication context rather than relying on an HTTP session.
- HTTP 401: authentication is missing or invalid. HTTP 403: authenticated caller lacks permission.

## 4. Practical API examples

| Method and path | What to explain |
|---|---|
| POST /api/auth/token | Login and token issuance |
| POST /api/appointments/directory/patients | Create fictional patient |
| POST /api/appointments/directory/doctors | Create fictional doctor |
| POST /api/appointments | Book with registered codes and future slot |
| GET /api/appointments | Read the list |
| PATCH /api/appointments/{id} | Reschedule an existing appointment |
| DELETE /api/appointments/{id} | Cancel appointment |
| GET /api/appointments/reports | Filter by doctor/date/upcoming or past |

The database uniqueness constraint prevents two appointments for the same provider and slot. The directory references are validated codes, not foreign keys in this demo.

## 5. CI and testing

MockMvc sends simulated HTTP requests to the configured application. Tests cover authorization, invalid input, duplicate booking, missing record, directory registration/update and report filters. GitHub Actions runs Maven clean verify and builds/smoke-tests the Docker image. A successful workflow is evidence that those configured checks passed, not proof of production readiness.

## 6. Practice checklist — do this yourself

Follow the README to configure local credentials and run the application. Open Swagger at /swagger-ui.html and the dashboard at /dashboard. Do not use real medical data.

- [ ] Obtain a scheduler token.
- [ ] Register a fictional patient and doctor.
- [ ] Create a future appointment; repeat the same slot and explain the conflict.
- [ ] Log in as reader; demonstrate a read request and rejected write.
- [ ] Show filter results in the dashboard.
- [ ] Trace one request through the real source files without reading the guide.
- [ ] Explain the JWT claims, BCrypt, roles, and 401 versus 403.
- [ ] Explain one CI test and one actual limitation.
- [ ] Practice the introduction aloud in your own words.

**Important:** This documentation completes the study-material preparation, not the learner's own local practice. No claim of professional production use or unaided authorship is warranted.
