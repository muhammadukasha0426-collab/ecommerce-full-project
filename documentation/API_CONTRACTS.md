# API Contracts

Single backend, three consumers. Version prefix `/api/v1`.

## 1. Base URLs

| Env | Backend | Admin | Store |
|---|---|---|---|
| local | `http://localhost:8080/api/v1` | `http://localhost:5173` | `http://localhost:5174` |
| prod (placeholder) | `https://api.mehraab.example/api/v1` | `https://admin.mehraab.example` | `https://www.mehraab.example` |

Frontends read `VITE_API_BASE_URL`. Swagger UI: `/swagger-ui.html` (non-prod).

## 2. Conventions

**Success envelope**
```json
{ "success": true, "data": { }, "message": null, "timestamp": "2026-01-01T10:00:00Z" }
```
**Paged**: `data` = `{ "content": [], "page": 0, "size": 20, "totalElements": 0, "totalPages": 0, "first": true, "last": true }`. Query: `?page=0&size=20&sort=createdAt,desc` (size ≤100, sort whitelisted).

**Error envelope** (all non-2xx)
```json
{ "success": false,
  "error": { "code": "VALIDATION_FAILED", "message": "Validation failed", "status": 422,
    "details": [ { "field": "email", "message": "must be a valid email" } ],
    "path": "/api/v1/auth/register", "requestId": "c0a8…" },
  "timestamp": "…" }
```
Codes: `VALIDATION_FAILED(422)`, `BAD_REQUEST(400)`, `UNAUTHENTICATED(401)`, `TOKEN_EXPIRED(401)`, `FORBIDDEN(403)`, `NOT_FOUND(404)`, `CONFLICT(409)`, `INSUFFICIENT_STOCK(409)`, `BUSINESS_RULE_VIOLATION(422)`, `RATE_LIMITED(429)`, `INTERNAL_ERROR(500)`.

**Other**: JSON camelCase; ISO-8601 UTC; money as decimal string-safe number with `currency`; IDs as numbers; `X-Request-Id` header echoed; `Idempotency-Key` header supported on `POST /store/checkout`.

## 3. Auth & JWT

- Header: `Authorization: Bearer <accessToken>` (access TTL 15 min; claims `sub, type, roles, perms, exp`).
- Refresh token: httpOnly cookie `mehraab_rt` (Path `/api/v1/auth`), rotated on each refresh; reuse → family revoked.
- Admin app only accepts `type=STAFF`; store only `CUSTOMER` (backend enforces by path rule `/admin/**` ⇒ STAFF).

| Method | Path | Access | Purpose |
|---|---|---|---|
| POST | `/auth/admin/login` | public | `{email,password}` → `{accessToken,expiresIn,user}` |
| POST | `/auth/customer/register` | public | `{firstName,lastName,email,phone,password}` |
| POST | `/auth/customer/login` | public | as above |
| POST | `/auth/refresh` | cookie | new access (+rotated cookie) |
| POST | `/auth/logout` | auth | revoke refresh family |
| POST | `/auth/forgot-password` | public | `{email}` (always 202) |
| POST | `/auth/reset-password` | public | `{token,newPassword}` |
| GET | `/auth/activate?token=` | public | activate account |
| GET | `/auth/me` | auth | current principal |

## 4. Roles & permissions (seed)

| Role | Permissions |
|---|---|
| SUPER_ADMIN | all |
| ADMIN | all except `STAFF_MANAGE`, `SETTINGS_PAYMENT_WRITE` |
| MANAGER | `PRODUCT_*`, `INVENTORY_*`, `ORDER_*`, `COUPON_*`, `REVIEW_MODERATE`, `REPORT_READ` |
| SUPPORT | `ORDER_READ`, `ORDER_UPDATE`, `CUSTOMER_READ`, `REVIEW_MODERATE`, `RETURN_*` |
| CUSTOMER | implicit ownership-based access to own data |

## 5. Storefront API (`/store`)

### Catalog (public)
| Method | Path | Notes |
|---|---|---|
| GET | `/store/products` | filters: `category, brand, color, size, minPrice, maxPrice, q, featured, inStock, sort(newest\|price_asc\|price_desc\|popular)` |
| GET | `/store/products/{slug}` | full detail (below) |
| GET | `/store/products/{slug}/related` | |
| GET | `/store/products/{slug}/reviews` | paged |
| GET | `/store/search/suggest?q=` | |
| GET | `/store/categories` | tree |
| GET | `/store/brands`, `/store/banners?placement=`, `/store/settings/public` | |

**Product detail response** (variant contract)
```json
{ "id": 12, "slug": "zari-embroidered-lawn-suit", "name": "…", "description": "…",
  "specifications": [ { "key": "Fabric", "value": "Lawn" } ],
  "category": { "id": 3, "name": "Lawn", "slug": "lawn" }, "brand": { "id": 1, "name": "Mehraab" },
  "basePrice": 12500.00, "compareAtPrice": 15000.00, "currency": "PKR",
  "ratingAverage": 4.6, "ratingCount": 38, "sizeGuide": { "unit": "in", "rows": [] },
  "defaultVariantId": 101, "has3d": true,
  "variants": [ {
    "id": 101, "colorName": "Emerald", "hex": "#0B6B4F", "available": true, "price": 12500.00,
    "images": [ { "id": 1, "url": "…", "thumbUrl": "…", "alt": "…", "isPrimary": true } ],
    "videos": [ { "id": 5, "url": "…", "posterUrl": "…" } ],
    "model3d": { "id": 7, "glbUrl": "…", "posterUrl": "…", "sizeBytes": 3200000,
      "textures": [ { "role": "EMBROIDERY", "meshTarget": "Dupatta", "url": "…", "repeat": [1,1] } ],
      "materialConfig": { "Kameez": { "color": "#0B6B4F", "roughness": 0.8, "metalness": 0 } },
      "camera": { "position": [0,1.2,3], "target": [0,1,0] } },
    "sizes": [ { "variantSizeId": 1001, "size": "M", "sku": "MHB-ZEL-EMR-M", "price": 12500.00, "stock": 7, "inStock": true, "lowStock": false } ]
  } ] }
```
`stock` is exposed capped (e.g. `min(available, 10)`) to avoid leaking exact inventory; `variants[].model3d` is `null` when none (viewer falls back to 2D).

### Collections, SEO & payment methods (public)
| Method | Path | Notes |
|---|---|---|
| GET | `/store/collections`, `/store/collections/{slug}` | collection + paged products + SEO block |
| GET | `/store/seo/resolve?type=&slug=` | returns `301` target from `slug_redirects` |
| GET | `/store/seo/sitemap/{products\|categories\|collections\|pages}?page=` | URL lists (slug, lastModified, images) for sitemap generation |
| GET | `/store/payment-methods` | active methods for the order total (`COD` at launch): `{code, displayName, fee}` |

Catalog responses (`products/{slug}`, `categories`, `collections/{slug}`) include `seo: { title, description, canonicalPath, ogImage, noindex }`.

### Customer (auth CUSTOMER)
| Method | Path | Purpose |
|---|---|---|
| GET/PUT | `/store/account/profile` | |
| GET/POST/PUT/DELETE | `/store/account/addresses[/{id}]` | |
| GET/POST/DELETE | `/store/wishlist[/{productId}]` | |
| GET | `/store/cart` | priced server-side |
| POST | `/store/cart/items` | `{variantSizeId, quantity}` |
| PATCH | `/store/cart/items/{itemId}` | `{quantity}` |
| DELETE | `/store/cart/items/{itemId}` | |
| POST | `/store/cart/merge` | merge guest items on login |
| POST / DELETE | `/store/cart/coupon` | `{code}` |
| POST | `/store/checkout/quote` | **public or CUSTOMER** — see §5a |
| POST | `/store/checkout` | **public or CUSTOMER** — see §5a |
| GET | `/store/orders` , `/store/orders/{orderNumber}` | own only (guest orders: use §5a tracking) |
| POST | `/store/orders/{orderNumber}/cancel` | while cancellable |
| POST | `/store/orders/{orderNumber}/returns` | `{items:[{orderItemId,quantity}],reason,type}` |
| GET | `/store/orders/{orderNumber}/tracking` | shipment events |
| POST | `/store/products/{id}/reviews` | verified buyers |

Cart item response includes `variantSizeId, productName, colorName, hex, size, sku, imageUrl, unitPrice, quantity, lineTotal, stock, available` — so UI stays in sync with selected variant.

## 5a. Guest & registered checkout

Checkout endpoints accept **no token (guest)** or a CUSTOMER token. Registration is never required. Currency is `PKR`; initial payment method is `COD`.

`POST /store/checkout/quote` and `POST /store/checkout` body:
```json
{ "items": [ { "variantSizeId": 1001, "quantity": 1 } ],
  "contact": { "email": "a@example.com", "phone": "+923001234567" },
  "shippingAddress": { "recipientName": "…", "phone": "…", "line1": "…", "line2": null, "city": "Lahore", "province": "Punjab", "postalCode": "54000", "country": "PK" },
  "addressId": null, "couponCode": null, "paymentMethod": "COD", "note": null }
```
- Guest: `items`, `contact` (email + PK phone validated) and `shippingAddress` required. Customer: `items` omitted → server cart is used; `addressId` may replace `shippingAddress`; `contact` defaults from profile.
- `Idempotency-Key` header required on `POST /store/checkout`.
- Server re-prices everything; never trusts client prices. Checkout response: `{ orderNumber, status, paymentStatus, grandTotal, currency, trackingToken? }` — `trackingToken` only for guests, returned once and emailed.
- Optional `createAccount` is **not** part of checkout; after placing, UI may offer registration (links existing guest orders by verified email).

**Guest order tracking & actions** (public, rate-limited 5/min/IP, generic `404` on any mismatch):
| Method | Path | Purpose |
|---|---|---|
| GET | `/store/orders/track/{trackingToken}` | order summary, status timeline, shipment events (token from email link) |
| POST | `/store/orders/track` | `{orderNumber, email}` or `{orderNumber, phone}` → same view |
| POST | `/store/orders/track/{trackingToken}/cancel` | cancel while cancellable |
| POST | `/store/orders/track/{trackingToken}/returns` | return/exchange request |

Tracking views expose masked PII only (`a***@example.com`, last 3 phone digits). Reviews remain limited to authenticated verified buyers.

## 6. Admin API (`/admin`, STAFF + permission)

| Area | Endpoints (all paged/filterable where lists) | Permission |
|---|---|---|
| Dashboard | `GET /admin/dashboard/summary`, `/sales?from&to&interval`, `/top-products`, `/low-stock`, `/recent-orders` | `REPORT_READ` |
| Products | `GET/POST /admin/products`, `GET/PUT/DELETE /admin/products/{id}`, `POST /{id}/publish`, `/unpublish`, `PUT /{id}/featured`, `PUT /{id}/related` | `PRODUCT_READ/WRITE` |
| Variants | `GET/POST /admin/products/{id}/variants`, `PUT/DELETE /admin/variants/{vid}`, `PUT /admin/variants/{vid}/sizes` (bulk SKU/size upsert) | `PRODUCT_WRITE` |
| Media | `POST /admin/products/{id}/media` (multipart; `variantId?`, `type`), `PUT /admin/media/reorder`, `PUT /admin/media/{id}/primary`, `DELETE /admin/media/{id}` | `PRODUCT_WRITE` |
| 3D | `POST /admin/variants/{vid}/model3d` (multipart GLB), `POST /admin/model3d/{id}/textures`, `PUT /admin/model3d/{id}` (materialConfig, camera, mesh map), `POST /admin/model3d/{id}/activate`, `DELETE …` | `PRODUCT_WRITE` |
| Catalog refs | CRUD `/admin/categories`, `/brands`, `/colors`, `/sizes` | `PRODUCT_WRITE` |
| Warehouses | CRUD `/admin/warehouses` (single `MAIN` at launch; UI shows list only when >1) | `INVENTORY_WRITE` |
| Inventory | `GET /admin/inventory?warehouseId=`, `POST /admin/inventory/{id}/adjust`, `GET /admin/inventory/{id}/movements`, `GET /admin/inventory/low-stock` | `INVENTORY_*` |
| Orders | `GET /admin/orders`, `GET /{id}`, `PUT /{id}/status`, `POST /{id}/cancel`, `POST /{id}/shipments`, `POST /{id}/payments/mark-paid` | `ORDER_*` |
| Returns/Refunds | `GET /admin/returns`, `PUT /admin/returns/{id}/(approve\|reject\|receive)`, `POST /admin/refunds`, `PUT /admin/refunds/{id}/process` | `RETURN_*`, `REFUND_APPROVE` |
| Shipping | `/admin/shipping/zones`, `/rates`, `/couriers`, `POST /admin/shipments/{id}/track-refresh` | `SHIPPING_MANAGE` |
| Customers | `GET /admin/customers`, `/{id}`, `/{id}/orders`, `PUT /{id}/status` | `CUSTOMER_READ/WRITE` |
| Marketing | CRUD `/admin/coupons`, `/promotions`, `/banners` | `COUPON_*`, `PROMO_*` |
| Reviews | `GET /admin/reviews`, `PUT /{id}/moderate` | `REVIEW_MODERATE` |
| Reports | `/admin/reports/(sales\|revenue\|best-sellers\|inventory\|customers\|returns)?from&to&format=json\|csv` | `REPORT_READ` |
| Staff | CRUD `/admin/staff`, `/admin/roles`, `GET /admin/permissions` | `STAFF_MANAGE` |
| Settings | `GET/PUT /admin/settings/{group}` (`store`,`payment`,`shipping`) | `SETTINGS_*` |
| Notifications | `GET /admin/notifications`, `PUT /{id}/read` | any staff |
| Audit | `GET /admin/audit-logs` | `AUDIT_READ` |

**Variant write contract**
```json
POST /admin/products/12/variants
{ "colorId": 4, "colorName": "Emerald", "hex": "#0B6B4F", "priceAdjustment": 0,
  "materialConfig": { }, "sizes": [ { "sizeId": 2, "sku": "MHB-ZEL-EMR-M", "priceAdjustment": 0, "initialStock": 10, "lowStockThreshold": 3 } ] }
```
SKU must be unique → `409 CONFLICT`.

## 7. Order lifecycle

`PENDING → CONFIRMED → PROCESSING → SHIPPED → DELIVERED → COMPLETED`; branches: `CANCELLED` (before SHIPPED), `RETURN_REQUESTED → RETURNED`, `REFUNDED`. Payment: `PENDING|PAID|FAILED|PARTIALLY_REFUNDED|REFUNDED`. Shipping: `NOT_SHIPPED|BOOKED|IN_TRANSIT|OUT_FOR_DELIVERY|DELIVERED|RETURNING|RETURNED`. Stock: reserved at checkout, committed on CONFIRMED (deducted), restored on cancel, restocked on return per condition.

## 8. Media & storage
Uploads go through `MediaStorageService` → `StorageProvider` (`LOCAL` dev, `S3`/`R2` later by configuration). API responses always return ready-to-use URLs built from storage keys; clients never see provider details. Admin media/3D responses additionally include `storageKey`.
Uploads are multipart through backend; limits: image 8 MB (jpeg/png/webp), video 50 MB (mp4), GLB 15 MB, texture 4 MB. Backend validates magic bytes, not just extension. Public URLs served from `/media/**` (static, long cache, hashed filenames).

## 9. Rate limits (initial)
Auth endpoints 10/min/IP; checkout 20/min/user-or-IP (guests by IP + email); guest tracking 5/min/IP; public catalog 120/min/IP; admin 300/min/user. Response `429` + `Retry-After`.
