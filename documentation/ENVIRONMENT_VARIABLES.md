# Environment Variables Reference

## Backend (`backend/`)
| Variable | Required | Default | Notes |
|---|---|---|---|
| `SPRING_PROFILES_ACTIVE` | Yes (prod) | `dev` | Use `prod` in production |
| `DB_URL` | Yes | `jdbc:postgresql://localhost:5432/ecommer` | PostgreSQL JDBC URL |
| `DB_USERNAME` | Yes | `mehraab` | Database user |
| `DB_PASSWORD` | Yes | — | Never commit |
| `DB_SCHEMA` | No | `ecommerce_backend` | Flyway & Hibernate schema |
| `JWT_SECRET` | Yes | — | Min 32 chars (256-bit) |
| `CORS_ALLOWED_ORIGINS` | Yes | — | Comma-separated HTTPS origins |
| `REFRESH_COOKIE_SECURE` | Yes (prod) | `true` | Must be `true` over HTTPS |
| `SWAGGER_ENABLED` | No | `false` | Keep `false` in production |
| `STORAGE_PROVIDER` | No | `local` | `local` or `s3` |

## Frontends (`admin-dashboard/`, `online-store/`)
| Variable | Required | Example |
|---|---|---|
| `VITE_API_BASE_URL` | Yes | `https://api.mehraab.pk/api/v1` |
