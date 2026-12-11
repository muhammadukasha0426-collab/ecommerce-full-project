# Database Design (PostgreSQL 16)

Conventions: `BIGINT GENERATED ALWAYS AS IDENTITY` PKs (public-facing IDs for orders use `order_number`); `snake_case`; money `NUMERIC(12,2)`; timestamps `TIMESTAMPTZ`; every table has `created_at`, `updated_at` (+ `created_by`, `updated_by` on admin-managed tables); `version BIGINT` on concurrency-sensitive tables; enums stored as `VARCHAR` with `CHECK` constraints (easier migrations than PG enums). **Soft delete** (`deleted_at TIMESTAMPTZ NULL`) on: users, customers, products, product_variants, categories, brands, addresses, coupons, promotions, banners, reviews. **No soft delete** (immutable/ledger): orders, order_items, payments, refunds, stock_movements, audit_logs. Unique constraints on soft-deletable tables are partial indexes `WHERE deleted_at IS NULL`.

## 1. ER diagram

```mermaid
erDiagram
  USERS ||--o{ USER_ROLES : has
  ROLES ||--o{ USER_ROLES : grants
  ROLES ||--o{ ROLE_PERMISSIONS : has
  PERMISSIONS ||--o{ ROLE_PERMISSIONS : in
  USERS ||--o{ REFRESH_TOKENS : owns
  USERS ||--o{ PASSWORD_RESET_TOKENS : requests
  USERS ||--o| CUSTOMERS : "is profile of"
  CUSTOMERS ||--o{ ADDRESSES : has
  CUSTOMERS ||--o| CARTS : has
  CARTS ||--o{ CART_ITEMS : contains
  CUSTOMERS ||--o| WISHLISTS : has
  WISHLISTS ||--o{ WISHLIST_ITEMS : contains

  CATEGORIES ||--o{ CATEGORIES : parent
  CATEGORIES ||--o{ PRODUCTS : classifies
  BRANDS ||--o{ PRODUCTS : makes
  PRODUCTS ||--o{ PRODUCT_SPECIFICATIONS : has
  COLLECTIONS ||--o{ COLLECTION_PRODUCTS : groups
  PRODUCTS ||--o{ COLLECTION_PRODUCTS : "listed in"
  PRODUCTS ||--o{ RELATED_PRODUCTS : relates
  PRODUCTS ||--o{ PRODUCT_VARIANTS : "has colors"
  COLORS ||--o{ PRODUCT_VARIANTS : defines
  PRODUCT_VARIANTS ||--o{ VARIANT_SIZES : "sellable SKUs"
  SIZES ||--o{ VARIANT_SIZES : defines
  PRODUCTS ||--o{ PRODUCT_MEDIA : has
  PRODUCT_VARIANTS ||--o{ PRODUCT_MEDIA : "variant media"
  PRODUCT_VARIANTS ||--o| PRODUCT_3D_MODELS : "active model"
  PRODUCT_3D_MODELS ||--o{ TEXTURE_ASSETS : uses
  PRODUCT_VARIANTS ||--o{ TEXTURE_ASSETS : "may reference"

  VARIANT_SIZES ||--o{ INVENTORY_ITEMS : "stock per warehouse"
  WAREHOUSES ||--o{ INVENTORY_ITEMS : holds
  WAREHOUSES ||--o{ SHIPMENTS : "ships from"
  ORDER_ITEMS ||--o{ ORDER_ITEM_ALLOCATIONS : "fulfilled from"
  INVENTORY_ITEMS ||--o{ ORDER_ITEM_ALLOCATIONS : allocates
  INVENTORY_ITEMS ||--o{ STOCK_MOVEMENTS : logs
  INVENTORY_ITEMS ||--o{ STOCK_RESERVATIONS : holds

  CUSTOMERS |o--o{ ORDERS : "places (nullable = guest)"
  PAYMENT_METHODS ||--o{ PAYMENTS : "configured by"
  PAYMENTS ||--o{ PAYMENT_WEBHOOK_EVENTS : receives
  ORDERS ||--o{ ORDER_ITEMS : contains
  VARIANT_SIZES ||--o{ ORDER_ITEMS : snapshot_of
  ORDERS ||--o{ ORDER_STATUS_HISTORY : tracks
  ORDERS ||--o{ PAYMENTS : paid_by
  PAYMENTS ||--o{ REFUNDS : refunded_by
  ORDERS ||--o{ RETURN_REQUESTS : returns
  RETURN_REQUESTS ||--o{ RETURN_ITEMS : lists
  ORDER_ITEMS ||--o{ RETURN_ITEMS : of
  ORDERS ||--o{ SHIPMENTS : shipped_by
  COURIERS ||--o{ SHIPMENTS : carries
  SHIPMENTS ||--o{ SHIPMENT_EVENTS : tracks
  SHIPPING_ZONES ||--o{ SHIPPING_RATES : prices
  COUPONS ||--o{ COUPON_REDEMPTIONS : used
  ORDERS ||--o{ COUPON_REDEMPTIONS : applies
  PROMOTIONS ||--o{ BANNERS : features
  PRODUCTS ||--o{ REVIEWS : reviewed
  CUSTOMERS ||--o{ REVIEWS : writes
  ORDER_ITEMS ||--o| REVIEWS : verifies
  USERS ||--o{ NOTIFICATIONS : receives
  USERS ||--o{ AUDIT_LOGS : performs
```

## 2. Tables

### Identity & access
| Table | Columns (key ones) | Constraints / indexes |
|---|---|---|
| `users` | id, email, password_hash, first_name, last_name, phone, user_type (`STAFF`/`CUSTOMER`), is_active, email_verified_at, failed_attempts, locked_until, last_login_at, deleted_at | UNIQUE(lower(email)) partial; idx(user_type) |
| `roles` | id, code (`SUPER_ADMIN`…), name, description, is_system | UNIQUE(code) |
| `permissions` | id, code (`PRODUCT_WRITE`), module, description | UNIQUE(code) |
| `user_roles` | user_id, role_id | PK(user_id, role_id), FKs |
| `role_permissions` | role_id, permission_id | PK composite, FKs |
| `refresh_tokens` | id, user_id, token_hash, family_id, expires_at, revoked_at, replaced_by, ip, user_agent | UNIQUE(token_hash); idx(user_id), idx(family_id) |
| `password_reset_tokens` | id, user_id, token_hash, expires_at, used_at | UNIQUE(token_hash) |
| `account_activation_tokens` | id, user_id, token_hash, expires_at, used_at | UNIQUE(token_hash) |

### Customers
| Table | Columns | Constraints |
|---|---|---|
| `customers` | id, user_id (FK, unique), date_of_birth, gender?, marketing_opt_in, last_active_at, deleted_at | UNIQUE(user_id) |
| `addresses` | id, customer_id, label, recipient_name, phone, line1, line2, city, province, postal_code, country (`PK`), is_default_shipping, is_default_billing, deleted_at | idx(customer_id); partial UNIQUE(customer_id) WHERE is_default_shipping |
| `carts` | id, customer_id (unique), coupon_id?, updated_at | UNIQUE(customer_id) |
| `cart_items` | id, cart_id, variant_size_id, quantity CHECK>0, unit_price_snapshot | UNIQUE(cart_id, variant_size_id) |
| `wishlists` / `wishlist_items` | wishlist_id, product_id, variant_id? , added_at | UNIQUE(wishlist_id, product_id) |

### Catalog
| Table | Columns | Constraints |
|---|---|---|
| `categories` | id, parent_id, name, slug, description, image_key, seo_title, seo_description, seo_image_key, seo_noindex, sort_order, is_active, deleted_at | UNIQUE(slug) partial; idx(parent_id) |
| `brands` | id, name, slug, logo_url, is_active, deleted_at | UNIQUE(slug) partial |
| `products` | id, name, slug, short_description, description, category_id, brand_id, fabric, care_instructions, base_price, compare_at_price, status (`DRAFT/PUBLISHED/ARCHIVED`), is_featured, published_at, size_guide_json, seo_title, seo_description, seo_image_key, seo_noindex, has_3d, version, deleted_at | UNIQUE(slug) partial; idx(category_id), idx(brand_id), idx(status, is_featured); GIN full-text index on `to_tsvector(name‖description)` |
| `product_specifications` | id, product_id, spec_key, spec_value, sort_order | idx(product_id) |
| `related_products` | product_id, related_product_id, sort_order | PK composite; CHECK(product_id<>related_product_id) |
| `colors` | id, name, hex_code (CHECK `^#[0-9A-Fa-f]{6}$`) | UNIQUE(name, hex_code) — reusable palette |
| `sizes` | id, code (`S`,`M`…), label, sort_order, measurement_json | UNIQUE(code) |
| `product_variants` | id, product_id, color_id, color_name (override), hex_code (copy), variant_code, price_adjustment, is_default, is_available, sort_order, material_config_json, texture_ref_id?, version, deleted_at | UNIQUE(product_id, color_id) partial; idx(product_id) |
| `variant_sizes` | id, variant_id, size_id, sku, price_adjustment (extra, default 0), is_available | **UNIQUE(sku)**; UNIQUE(variant_id, size_id) |
| `product_media` | id, product_id, variant_id NULL (NULL = shared), media_type (`IMAGE/VIDEO`), storage_provider, storage_key, thumbnail_key, poster_key, alt_text, width, height, size_bytes, mime_type, is_primary, sort_order | idx(product_id), idx(variant_id); partial UNIQUE(variant_id) WHERE is_primary |
| `product_3d_models` | id, product_id, variant_id (NULL = product-wide default), storage_provider, glb_key, glb_size_bytes, draco_compressed, poster_key, scale, default_camera_json, mesh_map_json, status (`PROCESSING/READY/FAILED`), is_active, version_no | idx(product_id), idx(variant_id); partial UNIQUE(variant_id) WHERE is_active |
| `texture_assets` | id, model_id NULL, variant_id NULL, role (`ALBEDO/NORMAL/ROUGHNESS/METALNESS/AO/EMBROIDERY/ALPHA`), storage_provider, storage_key, mesh_target, repeat_u, repeat_v, mime_type, size_bytes | idx(model_id), idx(variant_id) |

### Inventory
| Table | Columns | Constraints |
|---|---|---|
| `warehouses` | id, code, name, address fields, priority, is_default, is_active, deleted_at | UNIQUE(code); partial UNIQUE(is_default) WHERE is_default |
| `inventory_items` | id, warehouse_id, variant_size_id, quantity_on_hand, quantity_reserved, low_stock_threshold, version | CHECK(on_hand>=0), CHECK(reserved>=0 AND reserved<=on_hand); UNIQUE(warehouse_id, variant_size_id); idx(variant_size_id); idx where on_hand-reserved<=threshold |
| `stock_reservations` | id, inventory_item_id, order_id?, cart_id?, quantity, status (`ACTIVE/COMMITTED/RELEASED/EXPIRED`), expires_at | idx(status, expires_at) |
| `stock_movements` | id, inventory_item_id, movement_type (`INITIAL/ADJUSTMENT/SALE/CANCEL_RESTORE/RETURN_RESTOCK/RETURN_DISCARD/DAMAGE/CORRECTION`), quantity_delta, balance_after, reference_type, reference_id, reason, created_by, created_at | idx(inventory_item_id, created_at) |

### Orders & fulfilment
| Table | Columns | Constraints |
|---|---|---|
| `orders` | id, order_number, customer_id (**NULL for guests**), is_guest, contact_email, contact_phone, tracking_token_hash, idempotency_key, status, payment_status, shipping_status, subtotal, discount_total, shipping_total, grand_total, currency, coupon_code, shipping_address_json (snapshot), billing_address_json, customer_note, placed_at, cancelled_at, cancel_reason, delivered_at, version | UNIQUE(order_number); UNIQUE(tracking_token_hash); partial UNIQUE(idempotency_key); CHECK(customer_id IS NOT NULL OR is_guest); idx(lower(contact_email)); idx(customer_id, placed_at DESC); idx(status), idx(placed_at) |
| `order_items` | id, order_id, variant_size_id (nullable FK, SET NULL), product_id, product_name, variant_color_name, color_hex, size_label, sku, image_url, unit_price, quantity, discount_amount, line_total | idx(order_id); idx(variant_size_id) |
| `order_status_history` | id, order_id, from_status, to_status, note, changed_by, changed_at | idx(order_id) |
| `payments` | id, order_id, method (`COD`,`CARD`,`WALLET`,`BANK_TRANSFER`), gateway_code, provider_ref, amount, currency (`PKR`), idempotency_key, status (`PENDING/AUTHORIZED/PAID/FAILED/REFUNDED/PARTIALLY_REFUNDED`), paid_at, raw_payload_json | idx(order_id); UNIQUE(provider, provider_ref) partial |
| `refunds` | id, payment_id, return_request_id?, amount, reason, status (`PENDING/APPROVED/PROCESSED/REJECTED`), processed_by, processed_at | idx(payment_id) |
| `return_requests` | id, order_id, status (`REQUESTED/APPROVED/REJECTED/RECEIVED/COMPLETED`), reason, type (`RETURN/EXCHANGE`), admin_note, requested_at | idx(order_id) |
| `return_items` | id, return_request_id, order_item_id, quantity, condition (`RESTOCK/DISCARD`) | |
| `couriers` | id, code, name, is_active, config_json (non-secret; secrets via env), supports_cod | UNIQUE(code) |
| `shipping_zones` | id, name, provinces_json/cities_json, is_active | |
| `shipping_rates` | id, zone_id, min_weight, max_weight, min_order_total, rate, free_above, estimated_days_min/max | idx(zone_id) |
| `shipments` | id, order_id, warehouse_id, courier_id, tracking_number, status, direction (`OUTBOUND/RETURN`), cod_amount, booked_at, delivered_at, label_url, raw_payload_json | UNIQUE(courier_id, tracking_number); idx(order_id) |
| `shipment_events` | id, shipment_id, status, location, description, occurred_at | idx(shipment_id, occurred_at) |

### Marketing, engagement, system
| Table | Columns | Constraints |
|---|---|---|
| `coupons` | id, code, discount_type (`PERCENT/FIXED/FREE_SHIPPING`), value, min_order_total, max_discount, usage_limit, per_customer_limit, scope (`ALL/CATEGORY/PRODUCT`), scope_ids_json, starts_at, ends_at, is_active, deleted_at | UNIQUE(upper(code)) partial |
| `coupon_redemptions` | id, coupon_id, customer_id, order_id, amount, redeemed_at | UNIQUE(coupon_id, order_id) |
| `promotions` | id, name, slug, type, discount_type, value, rules_json, starts_at, ends_at, is_active, deleted_at | |
| `banners` | id, promotion_id?, title, subtitle, image_url, mobile_image_url, link_url, placement (`HOME_HERO/HOME_STRIP/CATEGORY`), sort_order, starts_at, ends_at, is_active, deleted_at | idx(placement, is_active) |
| `reviews` | id, product_id, customer_id, order_item_id?, rating CHECK 1..5, title, body, status (`PENDING/APPROVED/REJECTED`), is_verified_purchase, deleted_at | UNIQUE(customer_id, product_id) partial; idx(product_id, status) |
| `notifications` | id, user_id?, type, title, body, link, is_read, channel, status (`PENDING/SENT/FAILED`), attempts, created_at | idx(user_id, is_read) — doubles as outbox |
| `store_settings` | id, setting_key, setting_value, value_type, group_name, is_secret | UNIQUE(setting_key) |
| `audit_logs` | id, actor_user_id, action, entity_type, entity_id, old_value_json, new_value_json, ip, created_at | idx(entity_type, entity_id), idx(actor_user_id, created_at) |

## 3. Variant model rationale

`products` → `product_variants` (**one per color**, owns color, images, 3D, texture) → `variant_sizes` (**one per color+size**, owns SKU, own stock via `inventory_items`). This lets stock/SKU be exact per size while gallery/3D/texture are per color. Variant price = `products.base_price + product_variants.price_adjustment + variant_sizes.price_adjustment` (computed server-side only; cart/order store snapshots).

## 4. Flyway migration plan

| Version | Content |
|---|---|
| V1 | extensions (`pg_trgm`), identity & access tables |
| V2 | catalog tables (categories, brands, products, colors, sizes, variants, variant_sizes) + `collections`, `collection_products`, `slug_redirects` |
| V3 | media, 3D models, textures (storage-key based, provider-independent) |
| V4 | warehouses + inventory tables + constraints (multi-warehouse ready) |
| V5 | customers, addresses, cart, wishlist |
| V6 | orders (guest-capable), order_items, order_item_allocations, history, payment_methods, payments, payment_webhook_events, refunds, returns |
| V7 | couriers, shipping zones/rates, shipments |
| V8 | coupons, promotions, banners, reviews |
| V9 | notifications, settings, audit_logs |
| V10 | indexes (FTS, trigram, reporting) |
| V11 | seed: default warehouse `MAIN`, COD payment method, roles, permissions, role_permissions, sizes, base settings (currency `PKR`) (**no passwords**; first super-admin created via env-driven bootstrap runner) |

Rules: forward-only, never edit applied migrations, `spring.jpa.hibernate.ddl-auto=validate`.

## 5. Revision 2 additions

### 5.1 Guest & registered orders
- Every order stores `contact_email` + `contact_phone` (required for guests and customers) and the delivery address snapshot (`shipping_address_json`: recipient, phone, line1/2, city, province, postal code, country). Guests have no `users`/`customers` row; `customer_id` is NULL and `is_guest = true`.
- **Secure tracking:** at placement a 256-bit random `tracking_token` is generated; only its SHA-256 `tracking_token_hash` is stored. The raw token is returned once and emailed as a link. Alternative lookup: `order_number` + matching email or phone (rate-limited, generic failure). `order_number` is non-sequential (e.g. `MHB-` + date + random base32) so it can't be enumerated.
- Account linking: if a guest later registers with the same **verified** email, matching guest orders are attached (`customer_id` set; `is_guest` stays true for history). Registration is never forced.
- Guest carts are client-side only; the server cart table is for logged-in customers.
- Guest PII retention/anonymization on request is handled in Command 06.

### 5.2 Multi-warehouse inventory (single warehouse at launch)
- `warehouses` is seeded with one default `MAIN`. `inventory_items` is unique per (warehouse, variant_size); movements, reservations and low-stock checks work per inventory item, so adding warehouses needs **no schema change**.
- Storefront availability = SUM(on_hand - reserved) over active warehouses; launch logic uses the default warehouse behind an `AllocationStrategy` interface (later: nearest/priority/split).
- `order_item_allocations(id, order_item_id, inventory_item_id, quantity)` records which warehouse fulfils each line (one row at launch); returns restock to the allocated warehouse. `shipments.warehouse_id` records origin.
- Future, not created now: `stock_transfers`, `stock_transfer_items`.

### 5.3 Provider-independent storage
Tables never store full URLs for uploaded files. They store `storage_provider` (`LOCAL`, `S3`, `R2`) + `storage_key` (e.g. `products/12/variants/101/abc123.webp`). Public URLs are built at response time by `StorageProvider.publicUrl(key)` (local `/media/**`, CDN/R2 public domain, or signed URL). Moving to R2 = copy objects with the same keys and change configuration. Other image columns (`banners.image_url`, etc.) follow the same key rule in implementation.

### 5.4 Payments (PKR + COD, extensible)
- `payment_methods(id, code, display_name, gateway_code, is_active, sort_order, min_order_total, max_order_total, fee_fixed, fee_percent, config_json non-secret)`, seeded with `COD`. Secrets come from env only.
- `payments` records `gateway_code`, `currency`, amount, status. `payment_webhook_events(id, gateway_code, event_id, payload_json, signature_valid, processed_at, status)` with UNIQUE(gateway_code, event_id) gives idempotent webhook handling for future gateways.
- Currency: single store currency `PKR` (setting `store.currency`); every monetary record carries `currency`; no conversion logic.

### 5.5 SEO data
- `collections(id, name, slug, description, hero_image_key, seo_title, seo_description, seo_image_key, seo_noindex, type (`MANUAL`/`RULE`), rules_json, is_active, starts_at, ends_at, sort_order, deleted_at)` and `collection_products(collection_id, product_id, sort_order)`.
- `slug_redirects(id, entity_type, old_slug, new_slug, created_at)` UNIQUE(entity_type, old_slug) for 301 redirects on slug changes.

## 6. Reporting
Sales/revenue/best-sellers computed from `orders`/`order_items` with indexed date ranges; start with live queries, add materialized views (refreshed nightly) only if measured slow.
