# MEHRAAB Backend

Spring Boot 4 / Java 21 modular monolith (Maven) with PostgreSQL 16 + Flyway.

## Technology Stack

- **Java 21** (Amazon Corretto 21)
- **Spring Boot 4.0.10** (WebMVC, Security, Data JPA, Validation, Actuator)
- **PostgreSQL 16** + **Flyway** (`ddl-auto=validate`, schema source of truth in `src/main/resources/db/migration`)
- **JWT** (`jjwt 0.13.0`, HS256 access tokens + HttpOnly `mehraab_rt` refresh cookie with rotation & reuse detection)
- **MapStruct 1.6.3** + **Lombok**
- **Springdoc OpenAPI 3.0.3** (Swagger UI)
- **JUnit 5**, **MockMvc**, **ArchUnit**, **Embedded PostgreSQL** (fallback when Docker is unavailable) / **Testcontainers**

## Prerequisites

- Java 21 (`java -version`)
- Maven 3.9+ (`mvn -v`)
- PostgreSQL 16 running locally (for running the application)

## Local Database Setup (PostgreSQL)

Create the database and user:

```sql
CREATE USER mehraab WITH PASSWORD 'change-me';
CREATE DATABASE mehraab OWNER mehraab;
```

## Environment Variables (Windows PowerShell)

Copy `.env.example` to `.env` (never commit `.env`), or set environment variables in PowerShell before running:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/mehraab"
$env:DB_USERNAME="mehraab"
$env:DB_PASSWORD="change-me"
$env:JWT_SECRET="replace-with-a-32-char-minimum-secret-key"
$env:CORS_ALLOWED_ORIGINS="http://localhost:5173,http://localhost:5174"
$env:BOOTSTRAP_ADMIN_EMAIL="admin@mehraab.pk"
$env:BOOTSTRAP_ADMIN_PASSWORD="ChangeMe#2026"
```

## Build, Test & Run (Windows PowerShell)

```powershell
cd backend
mvn clean verify
mvn spring-boot:run
```

## Endpoints

- **Swagger UI** (dev/test): `http://localhost:8080/swagger-ui.html`
- **Health**: `http://localhost:8080/actuator/health`
- **Auth**: `/api/v1/auth/**`
- **Admin**: `/api/v1/admin/**` (requires `STAFF` + permission)
- **Store**: `/api/v1/store/**`

## Troubleshooting

- **`JWT_SECRET must be configured`**: Set `JWT_SECRET` (at least 32 characters) or run with `SPRING_PROFILES_ACTIVE=dev`.
- **Flyway validation error**: Never edit an already-applied migration; create a new `V<N>__description.sql` file.
