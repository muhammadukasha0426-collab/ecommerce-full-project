-- V4: warehouses and inventory (multi-warehouse ready; one default warehouse at launch)
CREATE TABLE warehouses (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code        VARCHAR(30)  NOT NULL,
    name        VARCHAR(150) NOT NULL,
    line1       VARCHAR(255),
    line2       VARCHAR(255),
    city        VARCHAR(100),
    province    VARCHAR(100),
    postal_code VARCHAR(20),
    country     CHAR(2)      NOT NULL DEFAULT 'PK',
    priority    INTEGER      NOT NULL DEFAULT 0,
    is_default  BOOLEAN      NOT NULL DEFAULT FALSE,
    is_active   BOOLEAN      NOT NULL DEFAULT TRUE,
    deleted_at  TIMESTAMPTZ,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    created_by  BIGINT,
    updated_by  BIGINT,
    CONSTRAINT uq_warehouses_code UNIQUE (code)
);
CREATE UNIQUE INDEX uq_warehouses_single_default ON warehouses (is_default) WHERE is_default;

CREATE TABLE inventory_items (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    warehouse_id        BIGINT      NOT NULL REFERENCES warehouses (id) ON DELETE RESTRICT,
    variant_size_id     BIGINT      NOT NULL REFERENCES variant_sizes (id) ON DELETE RESTRICT,
    quantity_on_hand    INTEGER     NOT NULL DEFAULT 0,
    quantity_reserved   INTEGER     NOT NULL DEFAULT 0,
    low_stock_threshold INTEGER     NOT NULL DEFAULT 0,
    version             BIGINT      NOT NULL DEFAULT 0,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by          BIGINT,
    updated_by          BIGINT,
    CONSTRAINT uq_inventory_warehouse_variant_size UNIQUE (warehouse_id, variant_size_id),
    CONSTRAINT ck_inventory_on_hand CHECK (quantity_on_hand >= 0),
    CONSTRAINT ck_inventory_reserved CHECK (quantity_reserved >= 0 AND quantity_reserved <= quantity_on_hand),
    CONSTRAINT ck_inventory_threshold CHECK (low_stock_threshold >= 0)
);
CREATE INDEX idx_inventory_variant_size ON inventory_items (variant_size_id);
CREATE INDEX idx_inventory_low_stock ON inventory_items (warehouse_id)
    WHERE (quantity_on_hand - quantity_reserved) <= low_stock_threshold;

CREATE TABLE stock_reservations (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    inventory_item_id BIGINT      NOT NULL REFERENCES inventory_items (id) ON DELETE RESTRICT,
    order_id          BIGINT,
    cart_id           BIGINT,
    quantity          INTEGER     NOT NULL,
    status            VARCHAR(15) NOT NULL DEFAULT 'ACTIVE',
    expires_at        TIMESTAMPTZ,
    created_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT ck_stock_reservations_qty CHECK (quantity > 0),
    CONSTRAINT ck_stock_reservations_status CHECK (status IN ('ACTIVE', 'COMMITTED', 'RELEASED', 'EXPIRED'))
);
CREATE INDEX idx_stock_reservations_status_expiry ON stock_reservations (status, expires_at);
CREATE INDEX idx_stock_reservations_item ON stock_reservations (inventory_item_id);

-- Immutable ledger: every inventory change is recorded here.
CREATE TABLE stock_movements (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    inventory_item_id BIGINT       NOT NULL REFERENCES inventory_items (id) ON DELETE RESTRICT,
    movement_type     VARCHAR(25)  NOT NULL,
    quantity_delta    INTEGER      NOT NULL,
    balance_after     INTEGER      NOT NULL,
    reference_type    VARCHAR(30),
    reference_id      BIGINT,
    reason            VARCHAR(500),
    created_by        BIGINT,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT ck_stock_movements_type CHECK (movement_type IN
        ('INITIAL', 'ADJUSTMENT', 'SALE', 'CANCEL_RESTORE', 'RETURN_RESTOCK', 'RETURN_DISCARD', 'DAMAGE', 'CORRECTION')),
    CONSTRAINT ck_stock_movements_balance CHECK (balance_after >= 0)
);
CREATE INDEX idx_stock_movements_item_created ON stock_movements (inventory_item_id, created_at);

CREATE FUNCTION prevent_ledger_mutation() RETURNS trigger AS $$
BEGIN
    RAISE EXCEPTION '% on % is not allowed: ledger tables are append-only', TG_OP, TG_TABLE_NAME;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_stock_movements_immutable
    BEFORE UPDATE OR DELETE ON stock_movements
    FOR EACH ROW EXECUTE FUNCTION prevent_ledger_mutation();
