# MEHRAAB Admin Dashboard

Luxury e-commerce administration portal (**NOIR ATELIER** design system) built with React 19, Vite, TypeScript, Tailwind CSS v4, TanStack Query, Zustand, React Router, and Recharts.

## Prerequisites

- **Node.js 20+** (verified on v24.11.1)
- **npm 10+**
- Running **MEHRAAB Backend** (`http://localhost:8080`) for live authentication, staff, roles, permissions, and customer APIs.

## Environment Variables

Copy `.env.example` to `.env`:

```powershell
Copy-Item .env.example .env
```

- `VITE_API_BASE_URL=http://localhost:8080/api/v1`

## Development & Build (Windows PowerShell)

```powershell
cd admin-dashboard
npm install
npm run dev
```

- **Dev server**: `http://localhost:5173`
- **Lint**: `npm run lint`
- **Tests**: `npm test`
- **Production build**: `npm run build`

## Authentication Flow

1. `POST /api/v1/auth/admin/login` issues a short-lived JWT access token (held in memory in Zustand) and sets an `HttpOnly` `mehraab_rt` refresh cookie.
2. On page reload or `401`, `POST /api/v1/auth/refresh` silently rotates the refresh cookie and restores the session.
3. Navigation and route guards enforce backend permissions (`USER_MANAGE`, `ROLE_MANAGE`, `CUSTOMER_VIEW`, etc.).
