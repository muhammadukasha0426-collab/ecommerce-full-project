-- V2: catalog (categories, brands, products, colors, sizes, variants, SKUs, collections, slug redirects)
CREATE TABLE categories (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    parent_id       BIGINT REFERENCES categories (id) ON DELETE RESTRICT,
    name            VARCHAR(150) NOT NULL,
    slug            VARCHAR(180) NOT NULL,
    description     TEXT,
    image_key       VARCHAR(500),
    seo_title       VARCHAR(255),
    seo_description VARCHAR(500),
    seo_image_key   VARCHAR(500),
    seo_noindex     BOOLEAN      NOT NULL DEFAULT FALSE,
    sort_order      INTEGER      NOT NULL DEFAULT 0,
    is_active       BOOLEAN      NOT NULL DEFAULT TRUE,
    deleted_at      TIMESTAMPTZ,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    created_by      BIGINT,
    updated_by      BIGINT,
    CONSTRAINT ck_categories_not_self_parent CHECK (parent_id IS NULL OR parent_id <> id)
);
CREATE UNIQUE INDEX uq_categories_slug_active ON categories (slug) WHERE deleted_at IS NULL;
CREATE INDEX idx_categories_parent ON categories (parent_id);

CREATE TABLE brands (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name       VARCHAR(150) NOT NULL,
    slug       VARCHAR(180) NOT NULL,
    logo_key   VARCHAR(500),
    is_active  BOOLEAN      NOT NULL DEFAULT TRUE,
    deleted_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_by BIGINT
);
CREATE UNIQUE INDEX uq_brands_slug_active ON brands (slug) WHERE deleted_at IS NULL;

CREATE TABLE products (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name              VARCHAR(255)   NOT NULL,
    slug              VARCHAR(280)   NOT NULL,
    short_description VARCHAR(500),
    description       TEXT,
    category_id       BIGINT         REFERENCES categories (id) ON DELETE RESTRICT,
    brand_id          BIGINT         REFERENCES brands (id) ON DELETE RESTRICT,
    fabric            VARCHAR(150),
    care_instructions TEXT,
    base_price        NUMERIC(12, 2) NOT NULL,
    compare_at_price  NUMERIC(12, 2),
    status            VARCHAR(20)    NOT NULL DEFAULT 'DRAFT',
    is_featured       BOOLEAN        NOT NULL DEFAULT FALSE,
    published_at      TIMESTAMPTZ,
    size_guide_json   JSONB,
    seo_title         VARCHAR(255),
    seo_description   VARCHAR(500),
    seo_image_key     VARCHAR(500),
    seo_noindex       BOOLEAN        NOT NULL DEFAULT FALSE,
    has_3d            BOOLEAN        NOT NULL DEFAULT FALSE,
    version           BIGINT         NOT NULL DEFAULT 0,
    deleted_at        TIMESTAMPTZ,
    created_at        TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at        TIMESTAMPTZ    NOT NULL DEFAULT now(),
    created_by        BIGINT,
    updated_by        BIGINT,
    CONSTRAINT ck_products_status CHECK (status IN ('DRAFT', 'PUBLISHED', 'ARCHIVED')),
    CONSTRAINT ck_products_base_price CHECK (base_price >= 0),
    CONSTRAINT ck_products_compare_price CHECK (compare_at_price IS NULL OR compare_at_price >= 0)
);
CREATE UNIQUE INDEX uq_products_slug_active ON products (slug) WHERE deleted_at IS NULL;
CREATE INDEX idx_products_category ON products (category_id);
CREATE INDEX idx_products_brand ON products (brand_id);
CREATE INDEX idx_products_status_featured ON products (status, is_featured);

CREATE TABLE product_specifications (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    product_id BIGINT       NOT NULL REFERENCES products (id) ON DELETE CASCADE,
    spec_key   VARCHAR(100) NOT NULL,
    spec_value VARCHAR(500) NOT NULL,
    sort_order INTEGER      NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_product_specifications_product ON product_specifications (product_id);

CREATE TABLE related_products (
    product_id         BIGINT      NOT NULL REFERENCES products (id) ON DELETE CASCADE,
    related_product_id BIGINT      NOT NULL REFERENCES products (id) ON DELETE CASCADE,
    sort_order         INTEGER     NOT NULL DEFAULT 0,
    created_at         TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at         TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (product_id, related_product_id),
    CONSTRAINT ck_related_products_distinct CHECK (product_id <> related_product_id)
);

CREATE TABLE colors (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name       VARCHAR(80) NOT NULL,
    hex_code   VARCHAR(7)  NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT ck_colors_hex CHECK (hex_code ~ '^#[0-9A-Fa-f]{6}$'),
    CONSTRAINT uq_colors_name_hex UNIQUE (name, hex_code)
);

CREATE TABLE sizes (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code             VARCHAR(20) NOT NULL,
    label            VARCHAR(50) NOT NULL,
    sort_order       INTEGER     NOT NULL DEFAULT 0,
    measurement_json JSONB,
    created_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_sizes_code UNIQUE (code)
);

CREATE TABLE product_variants (
    id                   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    product_id           BIGINT         NOT NULL REFERENCES products (id) ON DELETE CASCADE,
    color_id             BIGINT         NOT NULL REFERENCES colors (id) ON DELETE RESTRICT,
    color_name           VARCHAR(80)    NOT NULL,
    hex_code             VARCHAR(7)     NOT NULL,
    variant_code         VARCHAR(50),
    price_adjustment     NUMERIC(12, 2) NOT NULL DEFAULT 0,
    is_default           BOOLEAN        NOT NULL DEFAULT FALSE,
    is_available         BOOLEAN        NOT NULL DEFAULT TRUE,
    sort_order           INTEGER        NOT NULL DEFAULT 0,
    material_config_json JSONB,
    texture_ref_id       BIGINT,
    version              BIGINT         NOT NULL DEFAULT 0,
    deleted_at           TIMESTAMPTZ,
    created_at           TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at           TIMESTAMPTZ    NOT NULL DEFAULT now(),
    created_by           BIGINT,
    updated_by           BIGINT,
    CONSTRAINT ck_product_variants_hex CHECK (hex_code ~ '^#[0-9A-Fa-f]{6}$')
);
CREATE UNIQUE INDEX uq_product_variants_color_active ON product_variants (product_id, color_id) WHERE deleted_at IS NULL;
CREATE UNIQUE INDEX uq_product_variants_default ON product_variants (product_id) WHERE is_default AND deleted_at IS NULL;
CREATE INDEX idx_product_variants_product ON product_variants (product_id);

CREATE TABLE variant_sizes (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    variant_id       BIGINT         NOT NULL REFERENCES product_variants (id) ON DELETE CASCADE,
    size_id          BIGINT         NOT NULL REFERENCES sizes (id) ON DELETE RESTRICT,
    sku              VARCHAR(64)    NOT NULL,
    price_adjustment NUMERIC(12, 2) NOT NULL DEFAULT 0,
    is_available     BOOLEAN        NOT NULL DEFAULT TRUE,
    created_at       TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at       TIMESTAMPTZ    NOT NULL DEFAULT now(),
    CONSTRAINT uq_variant_sizes_sku UNIQUE (sku),
    CONSTRAINT uq_variant_sizes_variant_size UNIQUE (variant_id, size_id)
);
CREATE INDEX idx_variant_sizes_size ON variant_sizes (size_id);

CREATE TABLE collections (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name            VARCHAR(150) NOT NULL,
    slug            VARCHAR(180) NOT NULL,
    description     TEXT,
    hero_image_key  VARCHAR(500),
    seo_title       VARCHAR(255),
    seo_description VARCHAR(500),
    seo_image_key   VARCHAR(500),
    seo_noindex     BOOLEAN      NOT NULL DEFAULT FALSE,
    type            VARCHAR(10)  NOT NULL DEFAULT 'MANUAL',
    rules_json      JSONB,
    is_active       BOOLEAN      NOT NULL DEFAULT TRUE,
    starts_at       TIMESTAMPTZ,
    ends_at         TIMESTAMPTZ,
    sort_order      INTEGER      NOT NULL DEFAULT 0,
    deleted_at      TIMESTAMPTZ,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    created_by      BIGINT,
    updated_by      BIGINT,
    CONSTRAINT ck_collections_type CHECK (type IN ('MANUAL', 'RULE'))
);
CREATE UNIQUE INDEX uq_collections_slug_active ON collections (slug) WHERE deleted_at IS NULL;

CREATE TABLE collection_products (
    collection_id BIGINT      NOT NULL REFERENCES collections (id) ON DELETE CASCADE,
    product_id    BIGINT      NOT NULL REFERENCES products (id) ON DELETE CASCADE,
    sort_order    INTEGER     NOT NULL DEFAULT 0,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (collection_id, product_id)
);
CREATE INDEX idx_collection_products_product ON collection_products (product_id);

CREATE TABLE slug_redirects (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    entity_type VARCHAR(30)  NOT NULL,
    old_slug    VARCHAR(280) NOT NULL,
    new_slug    VARCHAR(280) NOT NULL,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uq_slug_redirects UNIQUE (entity_type, old_slug)
);
