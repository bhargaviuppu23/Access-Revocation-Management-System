# FSD-34 Access Revocation Management System — Backend

A Spring Boot REST API for user authentication and administrator-controlled access grants/revocations. Built for the T.I.M.E. FSD-34 assignment.

## Tech stack

- Java 24
- Spring Boot 3.5.9
- Spring Web, Spring Security, Spring Data MongoDB, Bean Validation
- MongoDB Atlas
- JWT (JJWT) authentication
- BCrypt password hashing
- Swagger UI / OpenAPI

## Core security rule

A user cannot restore their own access. Only an authenticated ADMIN can grant, revoke, or restore another user's access. Protected requests reload the user from MongoDB and check the current `accessStatus`, so an old JWT stops authorizing requests immediately after revocation.

Public registration always creates a `USER`; it never accepts a role from the request body. The first administrator is provisioned using environment variables, not a public registration endpoint.

## Project structure

```text
src/main/java/com/accessrevocation/
  config/       Security configuration and initial admin bootstrap
  controller/   Authentication, user and admin REST controllers
  dto/          Validated request and response records
  entity/       MongoDB User and AccessHistory documents
  enums/        Role, AccessStatus and HistoryAction
  exception/    API validation/error responses
  repository/   MongoDB repositories
  security/     JWT service and request filter
  service/      Authentication and access-management business logic
```

## MongoDB Atlas setup

1. Create a database user in Atlas.
2. Add your development IP address to Atlas Network Access.
3. Copy the Atlas connection string.
4. Replace the username/password placeholders and include a database name, for example `access_revocation_db`.
5. Set the environment variables before starting the application.

Never commit your real MongoDB URI, JWT secret, or admin password.

### Windows PowerShell environment variables

```powershell
$env:MONGODB_URI="mongodb+srv://USERNAME:PASSWORD@YOUR-CLUSTER.mongodb.net/access_revocation_db?retryWrites=true&w=majority"
$env:APP_JWT_SECRET="replace-this-with-a-long-random-secret-of-at-least-32-characters"
$env:ADMIN_EMAIL="admin@example.com"
$env:ADMIN_PASSWORD="Use-A-Strong-Password-Here-123!"
$env:ADMIN_NAME="System Administrator"
```

These variables apply to the current PowerShell window. Set them again in a new terminal.

## Run locally

Requires JDK 24. Maven does not need to be installed separately; the included `mvnw.cmd` downloads Maven 3.9.9 into your user profile on first use.

```powershell
.\mvnw.cmd spring-boot:run
```

Or build and run:

```powershell
.\mvnw.cmd clean package
java -jar target/access-revocation-system-1.0.0.jar
```

Server: `http://localhost:8080`

Swagger UI: `http://localhost:8080/swagger-ui/index.html`

OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## API endpoints

| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/auth/register` | Public; creates USER |
| POST | `/api/auth/login` | Public |
| GET | `/api/users/me` | Authenticated |
| GET | `/api/users/me/access-history` | Authenticated |
| GET | `/api/admin/users` | ADMIN |
| PUT | `/api/admin/grant/{userId}` | ADMIN |
| PUT | `/api/admin/revoke/{userId}` | ADMIN |
| PUT | `/api/admin/restore/{userId}` | ADMIN |
| GET | `/api/admin/history` | ADMIN |

For protected endpoints, send:

`Authorization: Bearer YOUR_JWT_TOKEN`

### Register a user

`POST /api/auth/register`

```json
{
  "name": "Example User",
  "email": "user@example.com",
  "password": "StrongPassword123"
}
```

### Login

`POST /api/auth/login`

```json
{
  "email": "user@example.com",
  "password": "StrongPassword123"
}
```

The response includes a JWT token and the user's ID, role and access status.

### Revoke access

`PUT /api/admin/revoke/{userId}`

```json
{
  "reason": "Access removed by administrator"
}
```

### Restore access

`PUT /api/admin/restore/{userId}`

```json
{
  "reason": "Access approved by administrator"
}
```

## MongoDB collections

### `users`

Stores user ID, name, unique email, BCrypt password hash, role (`USER` or `ADMIN`), access status (`ACTIVE` or `REVOKED`), and timestamps.

### `access_history`

Stores target user, action (`GRANTED`, `REVOKED`, `RESTORED`), administrator identity, reason, and timestamp.

## Important implementation notes

- No public API allows users to set their role to ADMIN.
- The initial ADMIN is created only when `ADMIN_EMAIL` and a strong `ADMIN_PASSWORD` are provided and that email does not already exist.
- ADMIN access changes cannot target the same administrator account.
- Every protected request checks the current MongoDB user record and active status.
- Access changes are recorded in `access_history`.
- For production, use HTTPS, restrict CORS to the real frontend origin, rotate secrets, add rate limiting, and consider transactional writes for status/history consistency.

## Assignment checklist

- [x] USER and ADMIN roles
- [x] Registration and login
- [x] JWT authentication
- [x] BCrypt password hashing
- [x] Database-persisted access status
- [x] ADMIN grant/revoke/restore endpoints
- [x] Access history
- [x] User self-restoration blocked
- [x] Current database status checked on protected requests
- [ ] Connect and test with your own MongoDB Atlas cluster
- [ ] Add frontend
- [ ] Deploy frontend and backend
- [ ] Add live URLs after deployment
