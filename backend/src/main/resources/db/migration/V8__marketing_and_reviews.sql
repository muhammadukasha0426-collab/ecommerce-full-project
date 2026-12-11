-- V8: coupons, promotions, banners, reviews
CREATE TABLE coupons (
    id                 BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code               VARCHAR(50)    NOT NULL,
    discount_type      VARCHAR(15)    NOT NULL,
    value              NUMERIC(12, 2) NOT NULL DEFAULT 0,
    min_order_total    NUMERIC(12, 2),
    max_discount       NUMERIC(12, 2),
    usage_limit        INTEGER,
    per_customer_limit INTEGER,
    scope              VARCHAR(10)    NOT NULL DEFAULT 'ALL',
    scope_ids_json     JSONB,
    starts_at          TIMESTAMPTZ,
    ends_at            TIMESTAMPTZ,
    is_active          BOOLEAN        NOT NULL DEFAULT TRUE,
    deleted_at         TIMESTAMPTZ,
    created_at         TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at         TIMESTAMPTZ    NOT NULL DEFAULT now(),
    created_by         BIGINT,
    updated_by         BIGINT,
    CONSTRAINT ck_coupons_type CHECK (discount_type IN ('PERCENT', 'FIXED', 'FREE_SHIPPING')),
    CONSTRAINT ck_coupons_scope CHECK (scope IN ('ALL', 'CATEGORY', 'PRODUCT')),
    CONSTRAINT ck_coupons_value CHECK (value >= 0)
);
CREATE UNIQUE INDEX uq_coupons_code_active ON coupons (upper(code)) WHERE deleted_at IS NULL;

CREATE TABLE coupon_redemptions (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    coupon_id   BIGINT         NOT NULL REFERENCES coupons (id) ON DELETE RESTRICT,
    customer_id BIGINT         REFERENCES customers (id) ON DELETE SET NULL,
    order_id    BIGINT         NOT NULL REFERENCES orders (id) ON DELETE RESTRICT,
    amount      NUMERIC(12, 2) NOT NULL,
    redeemed_at TIMESTAMPTZ    NOT NULL DEFAULT now(),
    created_at  TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ    NOT NULL DEFAULT now(),
    CONSTRAINT uq_coupon_redemptions UNIQUE (coupon_id, order_id)
);
CREATE INDEX idx_coupon_redemptions_customer ON coupon_redemptions (coupon_id, customer_id);

ALTER TABLE carts
    ADD CONSTRAINT fk_carts_coupon FOREIGN KEY (coupon_id) REFERENCES coupons (id) ON DELETE SET NULL;

CREATE TABLE promotions (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name          VARCHAR(150)   NOT NULL,
    slug          VARCHAR(180)   NOT NULL,
    type          VARCHAR(30)    NOT NULL,
    discount_type VARCHAR(15),
    value         NUMERIC(12, 2),
    rules_json    JSONB,
    starts_at     TIMESTAMPTZ,
    ends_at       TIMESTAMPTZ,
    is_active     BOOLEAN        NOT NULL DEFAULT TRUE,
    deleted_at    TIMESTAMPTZ,
    created_at    TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ    NOT NULL DEFAULT now(),
    created_by    BIGINT,
    updated_by    BIGINT
);
CREATE UNIQUE INDEX uq_promotions_slug_active ON promotions (slug) WHERE deleted_at IS NULL;

CREATE TABLE banners (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    promotion_id     BIGINT       REFERENCES promotions (id) ON DELETE SET NULL,
    title            VARCHAR(200) NOT NULL,
    subtitle         VARCHAR(300),
    image_key        VARCHAR(500) NOT NULL,
    mobile_image_key VARCHAR(500),
    link_url         VARCHAR(500),
    placement        VARCHAR(20)  NOT NULL,
    sort_order       INTEGER      NOT NULL DEFAULT 0,
    starts_at        TIMESTAMPTZ,
    ends_at          TIMESTAMPTZ,
    is_active        BOOLEAN      NOT NULL DEFAULT TRUE,
    deleted_at       TIMESTAMPTZ,
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at       TIMESTAMPTZ  NOT NULL DEFAULT now(),
    created_by       BIGINT,
    updated_by       BIGINT,
    CONSTRAINT ck_banners_placement CHECK (placement IN ('HOME_HERO', 'HOME_STRIP', 'CATEGORY'))
);
CREATE INDEX idx_banners_placement_active ON banners (placement, is_active);

CREATE TABLE reviews (
    id                   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    product_id           BIGINT       NOT NULL REFERENCES products (id) ON DELETE CASCADE,
    customer_id          BIGINT       NOT NULL REFERENCES customers (id) ON DELETE CASCADE,
    order_item_id        BIGINT       REFERENCES order_items (id) ON DELETE SET NULL,
    rating               SMALLINT     NOT NULL,
    title                VARCHAR(200),
    body                 TEXT,
    status               VARCHAR(10)  NOT NULL DEFAULT 'PENDING',
    is_verified_purchase BOOLEAN      NOT NULL DEFAULT FALSE,
    deleted_at           TIMESTAMPTZ,
    created_at           TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at           TIMESTAMPTZ  NOT NULL DEFAULT now(),
    created_by           BIGINT,
    updated_by           BIGINT,
    CONSTRAINT ck_reviews_rating CHECK (rating BETWEEN 1 AND 5),
    CONSTRAINT ck_reviews_status CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED'))
);
CREATE UNIQUE INDEX uq_reviews_customer_product ON reviews (customer_id, product_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_reviews_product_status ON reviews (product_id, status);
