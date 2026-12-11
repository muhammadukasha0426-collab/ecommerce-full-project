# Backend Package Structure

Root package: `com.mehraab.ecommerce` — Java 21, Spring Boot 3.3.x, Maven (`backend/pom.xml`).

## 1. Design: layer packages with module sub-packages

Each layer package contains one sub-package per business module, giving strict layer separation **and** module isolation:

```
com.mehraab.ecommerce
├── MehraabApplication.java
├── config/            SecurityConfig, CorsConfig, OpenApiConfig, JpaAuditingConfig, CacheConfig, AsyncConfig, RateLimitConfig, StorageProperties
├── security/          JwtService, JwtAuthenticationFilter, UserPrincipal, CustomUserDetailsService, PermissionEvaluator, RateLimitFilter, RequestIdFilter
├── constants/         ApiPaths, SecurityConstants, CacheNames, ErrorCodes
├── enums/             OrderStatus, PaymentStatus, PaymentMethod, ShipmentStatus, RefundStatus, ReturnStatus, StockMovementType, ProductStatus, AssetType, DiscountType, UserType, ReviewStatus, NotificationType, CouponScope
├── util/              SlugUtil, SkuGenerator, MoneyUtil, OrderNumberGenerator, FileTypeUtil, PageUtil
├── exception/         ApiException, ResourceNotFoundException, BusinessRuleException, ConflictException, ForbiddenOperationException, InsufficientStockException, GlobalExceptionHandler, ErrorResponse
├── validation/        @StrongPassword, @HexColor, @PkPhone, @ValidSku, @ValidGlbUrl + validators
├── audit/             AuditableEntity (MappedSuperclass), SoftDeletableEntity, AuditorAwareImpl, AuditEventPublisher
├── specification/     <module>/ProductSpecifications, OrderSpecifications, CustomerSpecifications, ReviewSpecifications … (filtering)
├── controller/        <module>/  (+ controller.admin.<module> and controller.store.<module> split, see §3)
├── service/           <module>/  interfaces
├── service/impl/      <module>/  implementations
├── repository/        <module>/  Spring Data interfaces
├── entity/            <module>/  JPA entities
├── dto/request/       <module>/
├── dto/response/      <module>/
└── mapper/            <module>/  MapStruct mappers
```

> Sub-packages follow the form `…controller.product`, `…service.impl.order`, etc. Cross-module calls go **only** through `service.<module>` interfaces (never another module's repository/entity internals); entity-to-entity JPA associations across modules are limited to IDs/`@ManyToOne` references listed in DATABASE_DESIGN.md. Enforced by an ArchUnit test in Command 02.

## 2. Business modules

| Module | Responsibility | Key classes (planned) |
|---|---|---|
| `auth` | Login, register, refresh, logout, password reset, activation | AuthController, AuthService, RefreshToken, PasswordResetToken |
| `user` | Staff accounts, profile, activation | User, UserService |
| `role` | Roles | Role, RoleService |
| `permission` | Permissions, role-permission mapping | Permission |
| `product` | Product aggregate, publishing, featured, related, specs | Product, ProductSpecification, RelatedProduct, ProductService |
| `category` | Category tree | Category |
| `brand` | Brands | Brand |
| `productvariant` | Color variants, size options (SKU), texture/material config | ProductVariant, VariantSize, ColorDefinition, SizeDefinition |
| `productimage` | Images & videos per product/variant | ProductMedia |
| `product3d` | GLB models, texture sets, material config | Product3DModel, TextureAsset |
| `inventory` | Stock levels, reservations, movements, low-stock | InventoryItem, StockReservation, StockMovement |
| `warehouse` | Warehouses, allocation strategy (single default at launch) | Warehouse, AllocationStrategy, DefaultWarehouseAllocationStrategy |
| `collection` | Curated/rule-based collections, slug redirects, SEO data | Collection, SlugRedirect |
| `storage` | Provider-independent file storage port & adapters | StorageProvider, LocalStorageProvider, S3CompatibleStorageProvider, MediaStorageService |
| `customer` | Customer profile & activity | Customer |
| `address` | Addresses | Address |
| `cart` | Server cart | Cart, CartItem |
| `wishlist` | Wishlist | Wishlist, WishlistItem |
| `order` | Guest + customer checkout, lifecycle, returns, secure guest tracking | Order, OrderStatusHistory, ReturnRequest, CheckoutService, OrderTrackingService, TrackingTokenService |
| `orderitem` | Order line snapshots | OrderItem |
| `payment` | Payments & gateway abstraction | Payment, PaymentGateway, CodPaymentGateway |
| `refund` | Refund records | Refund |
| `shipping` | Shipping zones/rates, shipments, tracking | ShippingZone, ShippingRate, Shipment, ShipmentEvent |
| `courier` | Courier providers config & adapters | Courier, CourierProvider |
| `coupon` | Coupons & redemptions | Coupon, CouponRedemption |
| `promotion` | Campaigns, banners | Promotion, Banner |
| `review` | Reviews & moderation | Review |
| `notification` | In-app + email notifications, outbox | Notification, EmailTemplate, NotificationService |
| `analytics` | Read-only report queries | AnalyticsService, report DTOs (native/JPQL projections) |
| `settings` | Store, payment, shipping settings (key/value, typed) | StoreSetting |
| `auditlog` | Admin action log | AuditLog |

## 3. Controller split and URL layout

- `controller.store.<module>` → `/api/v1/store/**` (public & customer)
- `controller.admin.<module>` → `/api/v1/admin/**` (staff, permission-guarded)
- `controller.auth` → `/api/v1/auth/**`
Services are shared; DTOs differ (`StoreProductResponse` vs `AdminProductResponse`).

## 4. Rules

1. Controllers: map HTTP ↔ DTO, `@Valid`, delegate. No logic, no repositories.
2. Services: business rules, transactions, authorization-by-ownership.
3. Repositories: queries only; `JpaSpecificationExecutor` for filtering; fetch joins/`@EntityGraph` to avoid N+1.
4. Entities never leave the service layer; MapStruct converts to DTO.
5. Pagination: `Pageable` → `PageResponse<T>`; max size 100; sortable-field whitelist per endpoint.
6. Naming: `XxxController`, `XxxService`/`XxxServiceImpl`, `XxxRepository`, `XxxRequest`/`XxxResponse`, `XxxMapper`, tables `snake_case` plural.
7. Cross-module reactions through Spring `ApplicationEvent`s (`OrderPlacedEvent`, `StockLowEvent`) published after commit.
8. Lombok: `@Getter/@Setter/@Builder` on entities (no `@Data` on entities); constructor injection via `@RequiredArgsConstructor`.

## 5. Test layout (later commands)

`src/test/java` mirrors packages; unit tests for services, `@DataJpaTest` + Testcontainers PostgreSQL for repositories, `@WebMvcTest` for controllers, ArchUnit for layering.

## 6. Ports & adapters (provider independence)

Business services depend on interfaces only; adapters are chosen by configuration (`@ConditionalOnProperty`), never by `if` in business code.

| Port (in `service.<module>`) | Adapters (in `service.impl.<module>`) | Selected by |
|---|---|---|
| `StorageProvider` — `put(key, stream, meta)`, `delete(key)`, `exists`, `publicUrl(key)`, `signedUrl(key, ttl)` | `LocalStorageProvider` (dev), `S3CompatibleStorageProvider` (AWS S3, Cloudflare R2, MinIO via endpoint + path-style flag) | `app.storage.provider=local\|s3`, `app.storage.s3.endpoint/bucket/public-base-url` (credentials from env) |
| `MediaStorageService` — validates type/size/magic bytes, generates keys, thumbnails, calls `StorageProvider`; the only class product/3D/banner services use | — | — |
| `PaymentGateway` — `code()`, `supports(order)`, `initiate`, `confirm`, `refund`, `handleWebhook(verifiedPayload)` | `CodPaymentGateway` (launch); later card/wallet adapters | `PaymentGatewayRegistry` resolves by `payment_methods.gateway_code`; adding a gateway = new adapter + DB row |
| `CourierProvider` | `ManualCourierProvider`, future couriers | `couriers.code` |
| `AllocationStrategy` — chooses warehouse(s) per order line | `DefaultWarehouseAllocationStrategy` | config |

Rules: `storage_key` (never URL) persisted; `PaymentGateway` implementations never mutate orders directly — they return results and `PaymentService` applies state transitions inside the checkout transaction; all webhooks are idempotent via `payment_webhook_events`.

## 7. Resources

```
src/main/resources/
├── application.yml, application-local.yml, application-prod.yml
├── db/migration/V1__…sql  (Flyway; see DATABASE_DESIGN.md §4)
└── templates/email/*.html
```
