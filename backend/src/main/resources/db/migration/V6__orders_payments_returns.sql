-- V6: orders (guest-capable), order items (snapshots), allocations, history, payments, refunds, returns
CREATE TABLE payment_methods (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code             VARCHAR(30)    NOT NULL,
    display_name     VARCHAR(100)   NOT NULL,
    gateway_code     VARCHAR(30)    NOT NULL,
    is_active        BOOLEAN        NOT NULL DEFAULT TRUE,
    sort_order       INTEGER        NOT NULL DEFAULT 0,
    min_order_total  NUMERIC(12, 2),
    max_order_total  NUMERIC(12, 2),
    fee_fixed        NUMERIC(12, 2) NOT NULL DEFAULT 0,
    fee_percent      NUMERIC(5, 2)  NOT NULL DEFAULT 0,
    config_json      JSONB,
    created_at       TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at       TIMESTAMPTZ    NOT NULL DEFAULT now(),
    CONSTRAINT uq_payment_methods_code UNIQUE (code)
);

CREATE TABLE orders (
    id                    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_number          VARCHAR(40)    NOT NULL,
    customer_id           BIGINT         REFERENCES customers (id) ON DELETE SET NULL,
    is_guest              BOOLEAN        NOT NULL DEFAULT FALSE,
    contact_email         VARCHAR(255)   NOT NULL,
    contact_phone         VARCHAR(20)    NOT NULL,
    tracking_token_hash   VARCHAR(64),
    idempotency_key       VARCHAR(100),
    status                VARCHAR(25)    NOT NULL DEFAULT 'PENDING',
    payment_status        VARCHAR(25)    NOT NULL DEFAULT 'PENDING',
    shipping_status       VARCHAR(25)    NOT NULL DEFAULT 'NOT_SHIPPED',
    subtotal              NUMERIC(12, 2) NOT NULL,
    discount_total        NUMERIC(12, 2) NOT NULL DEFAULT 0,
    shipping_total        NUMERIC(12, 2) NOT NULL DEFAULT 0,
    grand_total           NUMERIC(12, 2) NOT NULL,
    currency              CHAR(3)        NOT NULL DEFAULT 'PKR',
    coupon_code           VARCHAR(50),
    shipping_address_json JSONB          NOT NULL,
    billing_address_json  JSONB,
    customer_note         VARCHAR(1000),
    placed_at             TIMESTAMPTZ    NOT NULL DEFAULT now(),
    cancelled_at          TIMESTAMPTZ,
    cancel_reason         VARCHAR(500),
    delivered_at          TIMESTAMPTZ,
    version               BIGINT         NOT NULL DEFAULT 0,
    created_at            TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at            TIMESTAMPTZ    NOT NULL DEFAULT now(),
    created_by            BIGINT,
    updated_by            BIGINT,
    CONSTRAINT uq_orders_order_number UNIQUE (order_number),
    CONSTRAINT uq_orders_tracking_token UNIQUE (tracking_token_hash),
    CONSTRAINT ck_orders_guest_or_customer CHECK (customer_id IS NOT NULL OR is_guest),
    CONSTRAINT ck_orders_status CHECK (status IN ('PENDING', 'CONFIRMED', 'PROCESSING', 'SHIPPED', 'DELIVERED',
        'COMPLETED', 'CANCELLED', 'RETURN_REQUESTED', 'RETURNED', 'REFUNDED')),
    CONSTRAINT ck_orders_payment_status CHECK (payment_status IN ('PENDING', 'PAID', 'FAILED', 'PARTIALLY_REFUNDED', 'REFUNDED')),
    CONSTRAINT ck_orders_shipping_status CHECK (shipping_status IN ('NOT_SHIPPED', 'BOOKED', 'IN_TRANSIT',
        'OUT_FOR_DELIVERY', 'DELIVERED', 'RETURNING', 'RETURNED')),
    CONSTRAINT ck_orders_amounts CHECK (subtotal >= 0 AND discount_total >= 0 AND shipping_total >= 0 AND grand_total >= 0)
);
CREATE UNIQUE INDEX uq_orders_idempotency_key ON orders (idempotency_key) WHERE idempotency_key IS NOT NULL;
CREATE INDEX idx_orders_contact_email ON orders (lower(contact_email));
CREATE INDEX idx_orders_customer_placed ON orders (customer_id, placed_at DESC);
CREATE INDEX idx_orders_status ON orders (status);
CREATE INDEX idx_orders_placed_at ON orders (placed_at);

-- Snapshot columns keep order history independent of later catalog changes.
CREATE TABLE order_items (
    id                 BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_id           BIGINT         NOT NULL REFERENCES orders (id) ON DELETE RESTRICT,
    variant_size_id    BIGINT         REFERENCES variant_sizes (id) ON DELETE SET NULL,
    product_id         BIGINT         NOT NULL,
    product_name       VARCHAR(255)   NOT NULL,
    variant_color_name VARCHAR(80)    NOT NULL,
    color_hex          VARCHAR(7)     NOT NULL,
    size_label         VARCHAR(50)    NOT NULL,
    sku                VARCHAR(64)    NOT NULL,
    image_url          VARCHAR(500),
    unit_price         NUMERIC(12, 2) NOT NULL,
    quantity           INTEGER        NOT NULL,
    discount_amount    NUMERIC(12, 2) NOT NULL DEFAULT 0,
    line_total         NUMERIC(12, 2) NOT NULL,
    created_at         TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at         TIMESTAMPTZ    NOT NULL DEFAULT now(),
    CONSTRAINT ck_order_items_qty CHECK (quantity > 0),
    CONSTRAINT ck_order_items_amounts CHECK (unit_price >= 0 AND discount_amount >= 0 AND line_total >= 0)
);
CREATE INDEX idx_order_items_order ON order_items (order_id);
CREATE INDEX idx_order_items_variant_size ON order_items (variant_size_id);

CREATE TABLE order_item_allocations (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_item_id     BIGINT      NOT NULL REFERENCES order_items (id) ON DELETE RESTRICT,
    inventory_item_id BIGINT      NOT NULL REFERENCES inventory_items (id) ON DELETE RESTRICT,
    quantity          INTEGER     NOT NULL,
    created_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT ck_order_item_allocations_qty CHECK (quantity > 0)
);
CREATE INDEX idx_order_item_allocations_item ON order_item_allocations (order_item_id);
CREATE INDEX idx_order_item_allocations_inventory ON order_item_allocations (inventory_item_id);

CREATE TABLE order_status_history (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_id    BIGINT      NOT NULL REFERENCES orders (id) ON DELETE RESTRICT,
    from_status VARCHAR(25),
    to_status   VARCHAR(25) NOT NULL,
    note        VARCHAR(500),
    changed_by  BIGINT,
    changed_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_order_status_history_order ON order_status_history (order_id);

CREATE TABLE payments (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_id         BIGINT         NOT NULL REFERENCES orders (id) ON DELETE RESTRICT,
    method           VARCHAR(20)    NOT NULL,
    gateway_code     VARCHAR(30)    NOT NULL,
    provider_ref     VARCHAR(100),
    amount           NUMERIC(12, 2) NOT NULL,
    currency         CHAR(3)        NOT NULL DEFAULT 'PKR',
    idempotency_key  VARCHAR(100),
    status           VARCHAR(25)    NOT NULL DEFAULT 'PENDING',
    paid_at          TIMESTAMPTZ,
    raw_payload_json JSONB,
    created_at       TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at       TIMESTAMPTZ    NOT NULL DEFAULT now(),
    created_by       BIGINT,
    updated_by       BIGINT,
    CONSTRAINT ck_payments_method CHECK (method IN ('COD', 'CARD', 'WALLET', 'BANK_TRANSFER')),
    CONSTRAINT ck_payments_status CHECK (status IN ('PENDING', 'AUTHORIZED', 'PAID', 'FAILED', 'REFUNDED', 'PARTIALLY_REFUNDED')),
    CONSTRAINT ck_payments_amount CHECK (amount >= 0)
);
CREATE INDEX idx_payments_order ON payments (order_id);
CREATE UNIQUE INDEX uq_payments_provider_ref ON payments (gateway_code, provider_ref) WHERE provider_ref IS NOT NULL;
CREATE UNIQUE INDEX uq_payments_idempotency ON payments (idempotency_key) WHERE idempotency_key IS NOT NULL;

CREATE TABLE payment_webhook_events (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    payment_id      BIGINT REFERENCES payments (id) ON DELETE SET NULL,
    gateway_code    VARCHAR(30)  NOT NULL,
    event_id        VARCHAR(120) NOT NULL,
    payload_json    JSONB        NOT NULL,
    signature_valid BOOLEAN      NOT NULL DEFAULT FALSE,
    status          VARCHAR(15)  NOT NULL DEFAULT 'RECEIVED',
    processed_at    TIMESTAMPTZ,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uq_payment_webhook_events UNIQUE (gateway_code, event_id)
);
CREATE INDEX idx_payment_webhook_events_payment ON payment_webhook_events (payment_id);

CREATE TABLE return_requests (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_id     BIGINT       NOT NULL REFERENCES orders (id) ON DELETE RESTRICT,
    status       VARCHAR(15)  NOT NULL DEFAULT 'REQUESTED',
    type         VARCHAR(10)  NOT NULL DEFAULT 'RETURN',
    reason       VARCHAR(1000),
    admin_note   VARCHAR(1000),
    requested_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    created_by   BIGINT,
    updated_by   BIGINT,
    CONSTRAINT ck_return_requests_status CHECK (status IN ('REQUESTED', 'APPROVED', 'REJECTED', 'RECEIVED', 'COMPLETED')),
    CONSTRAINT ck_return_requests_type CHECK (type IN ('RETURN', 'EXCHANGE'))
);
CREATE INDEX idx_return_requests_order ON return_requests (order_id);

CREATE TABLE return_items (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    return_request_id BIGINT      NOT NULL REFERENCES return_requests (id) ON DELETE CASCADE,
    order_item_id     BIGINT      NOT NULL REFERENCES order_items (id) ON DELETE RESTRICT,
    quantity          INTEGER     NOT NULL,
    condition         VARCHAR(10),
    created_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT ck_return_items_qty CHECK (quantity > 0),
    CONSTRAINT ck_return_items_condition CHECK (condition IS NULL OR condition IN ('RESTOCK', 'DISCARD'))
);
CREATE INDEX idx_return_items_request ON return_items (return_request_id);

CREATE TABLE refunds (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    payment_id        BIGINT         NOT NULL REFERENCES payments (id) ON DELETE RESTRICT,
    return_request_id BIGINT         REFERENCES return_requests (id) ON DELETE SET NULL,
    amount            NUMERIC(12, 2) NOT NULL,
    reason            VARCHAR(500),
    status            VARCHAR(15)    NOT NULL DEFAULT 'PENDING',
    processed_by      BIGINT,
    processed_at      TIMESTAMPTZ,
    created_at        TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at        TIMESTAMPTZ    NOT NULL DEFAULT now(),
    created_by        BIGINT,
    updated_by        BIGINT,
    CONSTRAINT ck_refunds_amount CHECK (amount > 0),
    CONSTRAINT ck_refunds_status CHECK (status IN ('PENDING', 'APPROVED', 'PROCESSED', 'REJECTED'))
);
CREATE INDEX idx_refunds_payment ON refunds (payment_id);

ALTER TABLE stock_reservations
    ADD CONSTRAINT fk_stock_reservations_order FOREIGN KEY (order_id) REFERENCES orders (id) ON DELETE SET NULL;
