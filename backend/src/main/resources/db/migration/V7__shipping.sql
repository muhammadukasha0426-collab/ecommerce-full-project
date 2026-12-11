-- V7: couriers, shipping zones/rates, shipments
CREATE TABLE couriers (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code         VARCHAR(30)  NOT NULL,
    name         VARCHAR(100) NOT NULL,
    is_active    BOOLEAN      NOT NULL DEFAULT TRUE,
    config_json  JSONB,
    supports_cod BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    created_by   BIGINT,
    updated_by   BIGINT,
    CONSTRAINT uq_couriers_code UNIQUE (code)
);

CREATE TABLE shipping_zones (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    provinces_json JSONB,
    cities_json    JSONB,
    is_active     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    created_by    BIGINT,
    updated_by    BIGINT
);

CREATE TABLE shipping_rates (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    zone_id             BIGINT         NOT NULL REFERENCES shipping_zones (id) ON DELETE CASCADE,
    min_weight          NUMERIC(8, 3),
    max_weight          NUMERIC(8, 3),
    min_order_total     NUMERIC(12, 2),
    rate                NUMERIC(12, 2) NOT NULL,
    free_above          NUMERIC(12, 2),
    estimated_days_min  INTEGER,
    estimated_days_max  INTEGER,
    created_at          TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ    NOT NULL DEFAULT now(),
    CONSTRAINT ck_shipping_rates_rate CHECK (rate >= 0)
);
CREATE INDEX idx_shipping_rates_zone ON shipping_rates (zone_id);

CREATE TABLE shipments (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_id         BIGINT         NOT NULL REFERENCES orders (id) ON DELETE RESTRICT,
    warehouse_id     BIGINT         REFERENCES warehouses (id) ON DELETE RESTRICT,
    courier_id       BIGINT         REFERENCES couriers (id) ON DELETE RESTRICT,
    tracking_number  VARCHAR(100),
    status           VARCHAR(25)    NOT NULL DEFAULT 'BOOKED',
    direction        VARCHAR(10)    NOT NULL DEFAULT 'OUTBOUND',
    cod_amount       NUMERIC(12, 2),
    booked_at        TIMESTAMPTZ,
    delivered_at     TIMESTAMPTZ,
    label_url        VARCHAR(500),
    raw_payload_json JSONB,
    created_at       TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at       TIMESTAMPTZ    NOT NULL DEFAULT now(),
    created_by       BIGINT,
    updated_by       BIGINT,
    CONSTRAINT ck_shipments_direction CHECK (direction IN ('OUTBOUND', 'RETURN'))
);
CREATE UNIQUE INDEX uq_shipments_courier_tracking ON shipments (courier_id, tracking_number) WHERE tracking_number IS NOT NULL;
CREATE INDEX idx_shipments_order ON shipments (order_id);

CREATE TABLE shipment_events (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    shipment_id BIGINT       NOT NULL REFERENCES shipments (id) ON DELETE CASCADE,
    status      VARCHAR(25)  NOT NULL,
    location    VARCHAR(150),
    description VARCHAR(500),
    occurred_at TIMESTAMPTZ  NOT NULL,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_shipment_events_shipment ON shipment_events (shipment_id, occurred_at);
