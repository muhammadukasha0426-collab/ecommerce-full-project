# MEHRAAB — System Architecture

Premium Pakistani women's clothing e-commerce. Three independent applications, one backend.

## 1. Workspace layout (workspace root = project root)

```
/
├── backend/          Spring Boot 3 / Java 21 modular monolith (Maven)
├── admin-dashboard/  React + Vite + TS staff SPA
├── online-store/     React + Vite + TS customer storefront
└── documentation/    Central architecture docs (this folder)
```
Rules: no shared source code between apps; each has its own `package.json`/`pom.xml`, `.env.example`, build. Shared contracts live only in `API_CONTRACTS.md` (TypeScript types are hand-written per app, or later generated from the OpenAPI spec per app).

## 2. Context diagram

```mermaid
flowchart LR
  C[Customer browser] --> S[online-store SPA]
  A[Staff browser] --> D[admin-dashboard SPA]
  S -- REST/JSON + JWT --> B[backend :8080]
  D -- REST/JSON + JWT --> B
  B --> P[(PostgreSQL)]
  B --> F[(File storage: local disk -> S3-compatible later)]
  B -. adapters .-> PG[Payment gateways]
  B -. adapters .-> CR[Courier APIs]
  B -. adapter .-> M[SMTP email]
```
Frontends never touch PostgreSQL or storage credentials. Media is uploaded through the backend; public media is served via CDN-cacheable URLs.

## 3. Key decisions (ADR summary)

| # | Decision | Rationale |
|---|----------|-----------|
| 1 | Modular monolith | Small team, one deployable, transactional consistency for orders/stock. Modules communicate via service interfaces, never via another module's repository. |
| 2 | Package-by-layer at top, module-qualified inside (see BACKEND_PACKAGE_STRUCTURE.md) | Matches requested layout; module boundaries enforced by naming + ArchUnit test (Command 02+). |
| 3 | Spring Boot 3.3.x, Java 21, PostgreSQL 16, Flyway | Current LTS-compatible stack. |
| 4 | Stateless JWT (access 15 min, refresh 7 days, rotating, stored hashed in DB) | Revocable refresh; no Redis needed. |
| 5 | No Redis / broker / microservices | Not justified at launch. In-process Caffeine cache + Spring `@Async`/`@TransactionalEventListener` + DB-backed outbox table for notifications. Revisit if >1 instance needs shared rate-limit/cache. |
| 6 | Rate limiting via Bucket4j in-memory (per IP / per account on auth endpoints) | Single instance sufficient; swap to JDBC-backed later if scaled. |
| 7 | Money as `NUMERIC(12,2)`, currency PKR default | No floating point. |
| 8 | Soft delete (`deleted_at`) on catalog and customer-facing entities; never on financial/inventory ledgers | Preserve order history. |
| 9 | Storefront uses **Vite SSR (streaming) for indexable pages + SSG for static content pages**, client-only for cart/checkout/account (supersedes earlier CSR+prerender). See ONLINE_STORE_DESIGN §7. | Indexable, fresh price/stock; stays within the requested Vite/React stack. |
| 10 | Order snapshots (name, SKU, price, color, size) copied into `order_items` | Catalog edits must not alter history. |
| 11 | Guest **and** registered checkout; guests tracked by hashed token or order number + email/phone | No forced registration; `orders.customer_id` nullable. |
| 12 | Multi-warehouse-ready inventory (`warehouses`, per-warehouse `inventory_items`), one `MAIN` warehouse at launch | Avoids a risky stock-table migration later. |
| 13 | Storage via `StorageProvider` port; DB stores provider + key, not URLs | Local → Cloudflare R2/S3 by config only. |
| 14 | PKR + COD at launch behind `PaymentGateway` port and `payment_methods` table | Add gateways without touching order logic. |

## 4. Authentication & authorization

- Two principal types in one `users`-based security model: **staff** (`users` with roles) and **customers** (`customers` linked to a `users` row with role `CUSTOMER`). Single `/auth` module issues tokens for both; claims include `sub`, `roles`, `type` (`STAFF|CUSTOMER`), `perms` (staff only).
- Flow: `POST /auth/login` → `{accessToken, refreshToken, expiresIn}`. Access token in memory (Zustand); refresh token in `httpOnly; Secure; SameSite=Strict` cookie for the admin and storefront (cookie path `/api/v1/auth`). On 401, client calls `/auth/refresh` once, retries, else logs out. Refresh rotation with reuse detection (revoke family).
- Authorization: roles (`SUPER_ADMIN, ADMIN, MANAGER, SUPPORT, CUSTOMER`) → permissions (`PRODUCT_READ`, `PRODUCT_WRITE`, `ORDER_READ`, `ORDER_UPDATE`, `REFUND_APPROVE`, …). Enforced with `@PreAuthorize("hasAuthority('PRODUCT_WRITE')")` on controllers + service-level ownership checks for customers.
- Password: BCrypt (strength 12). Reset: single-use hashed token, 30 min expiry. Account activation via email token; `is_active` flag for deactivation (checked on every refresh).
- Guests: no account or JWT. Guest access to one order is granted only by a 256-bit tracking token (hash stored) or order number + email/phone, rate-limited; endpoints return generic `404` on mismatch.
- Brute-force: 5 failed attempts → 15 min lock (`failed_attempts`, `locked_until`).

## 5. Cross-cutting

| Concern | Approach |
|---------|----------|
| Config / secrets | `application.yml` + env vars only (`DB_URL`, `JWT_SECRET`, …). `.env.example` committed, `.env` git-ignored. No real credentials anywhere. |
| CORS | Allow-list from `APP_CORS_ORIGINS` (admin & store origins), credentials on. |
| Validation | Bean Validation on request DTOs + domain validators in `validation` package. |
| Errors | `@RestControllerAdvice` → standard error envelope (API_CONTRACTS §2). |
| Transactions | `@Transactional` at service layer only; read-only for queries; order placement is one transaction with pessimistic row locks on variant inventory. |
| Concurrency | `@Version` optimistic locking on products/variants/orders; `SELECT … FOR UPDATE` on inventory in checkout. |
| Auditing | JPA auditing (`created_at/by`, `updated_at/by`) + `audit_logs` for admin actions. |
| Logging | SLF4J JSON logs, correlation ID (`X-Request-Id`) via filter, no PII/tokens in logs. |
| Monitoring | Spring Actuator (health, metrics secured); Sentry-compatible hook optional (free tier) in frontends & backend. |
| API docs | springdoc-openapi at `/swagger-ui.html` (disabled in prod profile). |
| Caching | HTTP caching (ETag / Cache-Control) for catalog GETs; Caffeine for categories, settings, banners. |
| Media optimization | Server generates WebP/AVIF thumbnails (thumbnailator/ImageIO) on upload; videos limited (50 MB, MP4/H.264) with poster; GLB validated & size-capped (see 3D doc). |
| Backups | Nightly `pg_dump` + WAL archiving where host supports; weekly restore test; media bucket versioning. |
| Accessibility / SEO | WCAG 2.1 AA targets both apps; storefront: semantic HTML, per-route meta, JSON-LD Product, sitemap, prerender. |
| Environments | `local`, `staging`, `prod` Spring profiles; Vite `.env.[mode]`. |

## 6. Integration seams (ready, not implemented)

- `PaymentGateway` interface (`COD` impl first; `initiate`, `confirm`, `refund`, webhook verification) resolved via `PaymentGatewayRegistry`; `StorageProvider` (local → S3/R2); `AllocationStrategy` (warehouse selection). Details: BACKEND_PACKAGE_STRUCTURE §6. 
- `CourierProvider` interface (`quoteRate`, `bookShipment`, `track`, `cancel`, `bookReturn`); a `ManualCourierProvider` first, real couriers (e.g. TCS, Leopards, PostEx) added as adapters later.
- `NotificationChannel` (email now; SMS/WhatsApp later).

## 7. Assumptions

1. Currency PKR; single store, single language (English) at launch; i18n-ready strings.
2. Storage: local disk in development behind `StorageProvider`; Cloudflare R2 / any S3-compatible store added later via a second adapter and configuration (same keys, no business-logic change).
3. Guest checkout **and** registered checkout are both supported. Guest carts live client-side (merged on login); guest orders require email, phone and full delivery address, and are tracked via an emailed secure token or order number + email/phone.
4. Sizes are a global reference list (XS–XXL, plus custom stitching marked as future).
5. Tax is inclusive in prices; no tax engine.
6. Variant = one **color** of a product; **size** is an option beneath it with its own stock (SKU per color+size).
7. One warehouse (`MAIN`) at launch; schema, allocation records and APIs are already multi-warehouse-ready.
8. Currency PKR only; COD only; additional gateways plug into `PaymentGateway`.
