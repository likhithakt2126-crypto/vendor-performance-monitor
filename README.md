# Vendor Performance Monitor

Vendor Performance Monitor is a Java 17 + Spring Boot 3 backend service for monitoring vendor performance, managing vendor records, and supporting secure JWT authentication.

## Tech Stack

- Java 17
- Spring Boot 3.x
- PostgreSQL
- Redis caching
- Flyway database migrations
- Spring Security + JWT
- Docker + Docker Compose
- Maven
- Swagger / OpenAPI

## Project Structure

```
backend/
└── src/main/java/com/internship/tool/
    ├── controller/
    ├── service/
    ├── repository/
    ├── entity/
    ├── config/
    └── exception/
src/main/resources/
├── db/migration/
└── application.yml
```

## Prerequisites

- Java 17 JDK
- Docker Desktop
- Docker Compose
- Maven wrapper is included in the repository

## Environment Variables

Set the following environment variables before running the application:

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `SPRING_REDIS_HOST`
- `SPRING_REDIS_PORT`
- `APP_JWT_SECRET`
- `APP_JWT_EXPIRATION_MS`
- `SPRING_MAIL_HOST`
- `SPRING_MAIL_PORT`
- `SPRING_MAIL_USERNAME`
- `SPRING_MAIL_PASSWORD`

## Run with Docker Compose

From the project root:

```powershell
docker-compose up --build
```

The services started are:

- PostgreSQL database
- Redis cache
- Vendor Performance Monitor backend

## Run Locally with Maven

Build the application:

```powershell
.\mvnw.cmd clean package
```

Run the service:

```powershell
java -jar target/vendor-performance-monitor-0.0.1-SNAPSHOT.jar
```

## API Endpoints

- `POST /api/auth/login` - authenticate and receive a JWT
- `POST /api/auth/register` - create a new user
- `POST /api/auth/refresh` - refresh JWT token
- `GET /api/users/me` - get the authenticated user profile
- `GET /api/vendors/all` - list vendors with pagination and filters
- `GET /api/vendors/{id}` - fetch a single vendor by ID
- `POST /api/vendors/create` - create a new vendor (admin only)

## Swagger / API Documentation

Open the API docs after startup at:

```
http://localhost:8080/swagger-ui/index.html
```

## Database Migrations

Flyway migrations live in `src/main/resources/db/migration`. The initial migration creates `users` and `vendors` tables.

## Testing

Run unit tests:

```powershell
.\mvnw.cmd test
```

## Seeded Admin Credentials

The application seeds a default admin user at startup:

- username: `admin`
- email: `admin@vendor-monitor.local`
- password: `Admin@123`

## Notes

- The backend uses DTOs rather than exposing entities directly.
- Redis caching is enabled for vendor listing and detail queries.
- All sensitive values are provided through environment variables.
- Actuator health endpoints are exposed for production-ready checks.
