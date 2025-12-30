# House Maid Recruiting - Backend (Spring Boot)

This repository contains the Spring Boot backend for the House Maid Recruiting System.

## Tech stack
- Java 17
- Spring Boot 3.x
- Maven
- PostgreSQL
- Flyway DB migrations

## Quick start
1. Configure `src/main/resources/application.yml` with your local PostgreSQL credentials.
2. Start PostgreSQL and create database `maid_recruiting` (or edit the URL accordingly).
3. Run the application: `mvn spring-boot:run` — Flyway will apply the initial migration `V1__init.sql`.

## Next steps
- Implement security (JWT)
- Implement controllers, services, DTOs
- Add tests and Postman collection

---

## Thunder Client / Postman testing 🧪

You can use the included Postman-compatible collection `postman_collection.json` with Thunder Client (VS Code) or Postman:

1. Open Thunder Client (VS Code extension) or Postman.
2. Import the `postman_collection.json` file (File > Import in Thunder Client or Collections > Import in Postman).
3. Create an environment variable `baseUrl` (e.g. `http://localhost:8080`).
4. To test authentication flows:
   - Register an employer: `POST /api/auth/register` with body {email, password, userType: "EMPLOYER"}
   - Register a maid: `POST /api/auth/register` with body {email, password, userType: "MAID"}
   - Login: `POST /api/auth/login` and the collection will set `authToken` automatically (the login request includes a test script that calls `/api/users/me` and stores `meId`).
5. After login, other requests use `{{authToken}}` for the `Authorization: Bearer {{authToken}}` header.

Notes:
- Admin endpoints (e.g., `POST /api/admin/analytics/generate`) require a user with `ADMIN` role; you can set a user's role using SQL (update `users` table) or add an admin seed.
- The collection contains scripts that capture `jobId`, `conversationId` and `meId` where applicable.

Happy testing — tell me if you want me to add an environment file or a seed script to create an admin automatically. :)

---

## OpenAPI (Swagger)

This backend exposes OpenAPI documentation using springdoc.

- UI: GET `/swagger-ui/index.html` (also available at `/swagger-ui.html`)
- OpenAPI JSON: GET `/v3/api-docs`

If you run the app locally (e.g., `mvn spring-boot:run`), visit `http://localhost:8080/swagger-ui/index.html` to explore the API.

