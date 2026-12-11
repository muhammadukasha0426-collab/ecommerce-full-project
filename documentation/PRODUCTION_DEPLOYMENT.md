# Production Deployment Guide

## 1. Backend (Java 21 / Spring Boot 4.0.10)
- Build: `cd backend && mvn clean package -DskipTests`
- Run: `java -jar target/mehraab-backend-0.1.0-SNAPSHOT.jar --spring.profiles.active=prod`
- Health probe: `GET /actuator/health`
- Flyway runs automatically on startup against `${DB_SCHEMA:ecommerce_backend}` with `hibernate.ddl-auto=validate`.

## 2. Database (PostgreSQL 16)
- Create database and dedicated non-superuser role.
- Ensure `ecommerce_backend` schema is owned by the application role.

## 3. Admin Dashboard & Online Store (Vite + React)
- Build Admin: `cd admin-dashboard && npm ci && npm run build` → serve `dist/` over HTTPS (`admin.mehraab.pk`).
- Build Store: `cd online-store && npm ci && npm run build` → serve `dist/` over HTTPS (`www.mehraab.pk`).
- Set `VITE_API_BASE_URL=https://api.mehraab.pk/api/v1` at build time.
- Configure `CORS_ALLOWED_ORIGINS` on the backend to match both HTTPS origins.
