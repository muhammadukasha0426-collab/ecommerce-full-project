-- V5: customer profile, addresses, carts, wishlists
CREATE TABLE customers (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id          BIGINT      NOT NULL REFERENCES users (id) ON DELETE RESTRICT,
    date_of_birth    DATE,
    gender           VARCHAR(10),
    marketing_opt_in BOOLEAN     NOT NULL DEFAULT FALSE,
    last_active_at   TIMESTAMPTZ,
    deleted_at       TIMESTAMPTZ,
    created_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by       BIGINT,
    updated_by       BIGINT,
    CONSTRAINT uq_customers_user UNIQUE (user_id),
    CONSTRAINT ck_customers_gender CHECK (gender IS NULL OR gender IN ('FEMALE', 'MALE', 'OTHER'))
);

CREATE TABLE addresses (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_id         BIGINT       NOT NULL REFERENCES customers (id) ON DELETE CASCADE,
    label               VARCHAR(50),
    recipient_name      VARCHAR(150) NOT NULL,
    phone               VARCHAR(20)  NOT NULL,
    line1               VARCHAR(255) NOT NULL,
    line2               VARCHAR(255),
    city                VARCHAR(100) NOT NULL,
    province            VARCHAR(100) NOT NULL,
    postal_code         VARCHAR(20),
    country             CHAR(2)      NOT NULL DEFAULT 'PK',
    is_default_shipping BOOLEAN      NOT NULL DEFAULT FALSE,
    is_default_billing  BOOLEAN      NOT NULL DEFAULT FALSE,
    deleted_at          TIMESTAMPTZ,
    created_at          TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ  NOT NULL DEFAULT now(),
    created_by          BIGINT,
    updated_by          BIGINT
);
CREATE INDEX idx_addresses_customer ON addresses (customer_id);
CREATE UNIQUE INDEX uq_addresses_default_shipping ON addresses (customer_id) WHERE is_default_shipping AND deleted_at IS NULL;
CREATE UNIQUE INDEX uq_addresses_default_billing ON addresses (customer_id) WHERE is_default_billing AND deleted_at IS NULL;

-- coupon_id foreign key is added in V8 once coupons exist.
CREATE TABLE carts (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_id BIGINT      NOT NULL REFERENCES customers (id) ON DELETE CASCADE,
    coupon_id   BIGINT,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_carts_customer UNIQUE (customer_id)
);

CREATE TABLE cart_items (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    cart_id             BIGINT         NOT NULL REFERENCES carts (id) ON DELETE CASCADE,
    variant_size_id     BIGINT         NOT NULL REFERENCES variant_sizes (id) ON DELETE CASCADE,
    quantity            INTEGER        NOT NULL,
    unit_price_snapshot NUMERIC(12, 2) NOT NULL,
    created_at          TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ    NOT NULL DEFAULT now(),
    CONSTRAINT ck_cart_items_qty CHECK (quantity > 0),
    CONSTRAINT uq_cart_items_cart_variant UNIQUE (cart_id, variant_size_id)
);

CREATE TABLE wishlists (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_id BIGINT      NOT NULL REFERENCES customers (id) ON DELETE CASCADE,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_wishlists_customer UNIQUE (customer_id)
);

CREATE TABLE wishlist_items (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    wishlist_id BIGINT      NOT NULL REFERENCES wishlists (id) ON DELETE CASCADE,
    product_id  BIGINT      NOT NULL REFERENCES products (id) ON DELETE CASCADE,
    variant_id  BIGINT      REFERENCES product_variants (id) ON DELETE SET NULL,
    added_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_wishlist_items UNIQUE (wishlist_id, product_id)
);

ALTER TABLE stock_reservations
    ADD CONSTRAINT fk_stock_reservations_cart FOREIGN KEY (cart_id) REFERENCES carts (id) ON DELETE SET NULL;
