# Development Roadmap

Six commands. Each ends with a working, verifiable state. Apps stay separate throughout.

| Command | Scope | Done when |
|---|---|---|
| **01** (this) | Architecture, folders, 8 docs | Docs exist; folders exist; no code |
| **02** | Backend foundation & core | `mvn verify` green; app boots against local PostgreSQL; Swagger up |
| **03** | Admin dashboard | Staff can log in and manage catalog/inventory/orders via real API |
| **04** | Backend commerce completion + admin integration for sales | Full order/payment/shipping/marketing/reports APIs |
| **05** | Online store | Customer can browse, pick variant, view 3D, checkout (COD) |
| **06** | Hardening, QA, deployment | Security/perf checks pass, deploy docs & backups |

> Note: ordering rationale — backend core first because both frontends depend on its contracts. Command 03 builds the admin on the catalog APIs; remaining backend modules (orders etc.) are finished in 04 so the admin order/report pages and the store checkout can use them.

## Command 02 — Backend foundation
1. `backend/pom.xml` (Spring Boot 3.3.x, Java 21, web, security, data-jpa, validation, postgresql, flyway-core + flyway-database-postgresql, jjwt, springdoc, mapstruct, lombok, bucket4j, caffeine, testcontainers, archunit), `.env.example`, `application*.yml`, `.gitignore`.
2. Package skeleton per BACKEND_PACKAGE_STRUCTURE.md; common infra: `ApiResponse`, `PageResponse`, `GlobalExceptionHandler`, auditing base entities, request-id filter, CORS, rate-limit filter.
3. Flyway V1–V5, V9–V11 (identity, catalog, media/3D, inventory, customers, settings/audit, seeds) + entities/repos.
4. Auth module: admin/customer login, register, refresh rotation, reset/activation, lockout; RBAC + permissions; first super-admin bootstrap from env.
5. Catalog modules: category, brand, color/size refs, product, variant(+sizes/SKU), media upload (local storage), product3d + textures, inventory (adjust, movements, reservation), public store catalog endpoints, specifications for filtering/search.
6. Ports & adapters: `StorageProvider` (`LocalStorageProvider` + `S3CompatibleStorageProvider` skeleton configurable for R2/MinIO) behind `MediaStorageService`; `warehouse` module with seeded `MAIN` warehouse and per-warehouse inventory; `collection` + `slug_redirects` + SEO fields; `payment_methods` seed (COD); store currency setting `PKR`.
7. Tests: services, auth integration (Testcontainers), ArchUnit layering, storage adapter contract test. Verify `mvn verify` and run app.

## Command 03 — Admin dashboard
1. Scaffold Vite+TS+Tailwind; design tokens, `ui/` kit, layout (sidebar/header/breadcrumb/command palette/theme).
2. Auth flow, API client with refresh, guards, permissions.
3. Pages: dashboard (stubbed with real endpoints as available), categories, brands, attributes, products list + tabbed product form (variants/sizes/SKU, color-specific media, 3D & textures), inventory.
4. Loading/empty/error/success states everywhere; responsive & dark mode; lint, typecheck, build, component tests.

## Command 04 — Backend commerce + admin sales pages
1. Flyway V6–V8, V10: orders, payments, refunds, returns, shipping, couriers, coupons, promotions, banners, reviews, notifications.
2. Cart, wishlist, **guest + customer** checkout quote and order placement (contact + address validation, transactional, warehouse-aware stock locking via `AllocationStrategy`, idempotency), secure guest tracking (token hash, rate limits, masked PII), guest→account order linking, lifecycle transitions, cancel/return/refund, stock restoration. `PaymentGatewayRegistry` + `CodPaymentGateway`.
3. `PaymentGateway`(COD) and `CourierProvider`(manual) interfaces; shipping rates; coupon engine; notification outbox + email.
4. Analytics/report endpoints, dashboard summary, CSV export.
5. Admin pages: orders, returns/refunds, shipments, customers, coupons/promotions/banners, reviews, reports, shipping/payment/store settings, staff/roles, audit log.
6. Integration tests for checkout concurrency (no oversell), refunds, coupons.

## Command 05 — Online store
1. Scaffold, design tokens, fonts, layouts, Lenis+GSAP provider, motion primitives, API client/auth.
2. Home, shop, category, search, wishlist, cart drawer/page, checkout, auth, account, orders, tracking, content pages.
3. Product detail with selection-store, gallery, video, size guide, reviews, related.
4. 3D viewer (lazy, Draco/KTX2, fallback, fullscreen, reset, variant/texture switching) per THREE_D doc.
5. SEO per ONLINE_STORE_DESIGN §7: SSR spike first, then SSR for indexable routes + SSG for static pages, meta/canonical/OG, JSON-LD, sitemaps, robots; guest checkout & tracking UI; a11y, performance budgets, responsive QA; lint/typecheck/build/tests.

## Command 06 — Hardening & release
1. Security review: authz matrix tests, JWT/cookie settings, headers (CSP, HSTS), upload validation, rate limits, dependency audit (`mvn dependency-check`, `npm audit`).
2. Performance: query plans/indexes, N+1 audit, Lighthouse on key pages, bundle analysis, image/3D budgets.
3. E2E smoke (Playwright): browse → variant → cart → checkout → admin sees order → ship → deliver.
4. Ops: Dockerfiles + `docker-compose.yml` (postgres, backend, two static frontends behind nginx), env docs, backup/restore scripts, logging/monitoring setup, seed demo data script.
5. Final docs refresh, runbook, known-issues list.

## Cross-command rules
- Update only the relevant doc when a decision changes; log changes in "Decision log" below.
- Never merge app code across `backend/`, `admin-dashboard/`, `online-store/`.
- Every command ends with: build + tests run and reported honestly.

## Decision log
| Date | Decision |
|---|---|
| 2026-12-10 | Modular monolith, PostgreSQL, Flyway, JWT w/ rotating refresh cookie; no Redis/broker/microservices. |
| 2026-12-10 | Variant = color; size rows hold SKU + stock; 3D asset resolution order per THREE_D doc. |
| 2026-12-10 | ~~Guest checkout out of scope~~ — **superseded (revision 2):** guest and registered checkout both supported; COD only at launch behind `PaymentGateway`; PKR only. |
| 2026-12-10 | Revision 2: multi-warehouse-ready inventory (one `MAIN` warehouse at launch). |
| 2026-12-10 | Revision 2: provider-independent storage (`StorageProvider`, keys in DB; local → R2/S3 by config). |
| 2026-12-10 | ~~CSR + prerender~~ — **superseded (revision 2):** Vite SSR for indexable routes, SSG for static pages, CSR + noindex for private routes; Command 05 begins with an SSR spike. |
