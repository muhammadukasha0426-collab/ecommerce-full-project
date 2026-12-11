-- V3: media, 3D models, textures. Only storage keys are stored, never URLs.
CREATE TABLE product_media (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    product_id       BIGINT       NOT NULL REFERENCES products (id) ON DELETE CASCADE,
    variant_id       BIGINT       REFERENCES product_variants (id) ON DELETE CASCADE,
    media_type       VARCHAR(10)  NOT NULL,
    storage_provider VARCHAR(10)  NOT NULL DEFAULT 'LOCAL',
    storage_key      VARCHAR(500) NOT NULL,
    thumbnail_key    VARCHAR(500),
    poster_key       VARCHAR(500),
    alt_text         VARCHAR(255),
    width            INTEGER,
    height           INTEGER,
    size_bytes       BIGINT,
    mime_type        VARCHAR(100),
    is_primary       BOOLEAN      NOT NULL DEFAULT FALSE,
    sort_order       INTEGER      NOT NULL DEFAULT 0,
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at       TIMESTAMPTZ  NOT NULL DEFAULT now(),
    created_by       BIGINT,
    updated_by       BIGINT,
    CONSTRAINT ck_product_media_type CHECK (media_type IN ('IMAGE', 'VIDEO')),
    CONSTRAINT ck_product_media_provider CHECK (storage_provider IN ('LOCAL', 'S3', 'R2')),
    CONSTRAINT ck_product_media_size CHECK (size_bytes IS NULL OR size_bytes >= 0)
);
CREATE INDEX idx_product_media_product ON product_media (product_id);
CREATE INDEX idx_product_media_variant ON product_media (variant_id);
CREATE UNIQUE INDEX uq_product_media_primary_variant ON product_media (variant_id) WHERE is_primary AND variant_id IS NOT NULL;

CREATE TABLE product_3d_models (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    product_id          BIGINT         NOT NULL REFERENCES products (id) ON DELETE CASCADE,
    variant_id          BIGINT         REFERENCES product_variants (id) ON DELETE CASCADE,
    storage_provider    VARCHAR(10)    NOT NULL DEFAULT 'LOCAL',
    glb_key             VARCHAR(500)   NOT NULL,
    glb_size_bytes      BIGINT,
    draco_compressed    BOOLEAN        NOT NULL DEFAULT FALSE,
    poster_key          VARCHAR(500),
    scale               NUMERIC(10, 4) NOT NULL DEFAULT 1,
    default_camera_json JSONB,
    mesh_map_json       JSONB,
    status              VARCHAR(15)    NOT NULL DEFAULT 'PROCESSING',
    is_active           BOOLEAN        NOT NULL DEFAULT FALSE,
    version_no          INTEGER        NOT NULL DEFAULT 1,
    created_at          TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ    NOT NULL DEFAULT now(),
    created_by          BIGINT,
    updated_by          BIGINT,
    CONSTRAINT ck_product_3d_status CHECK (status IN ('PROCESSING', 'READY', 'FAILED')),
    CONSTRAINT ck_product_3d_provider CHECK (storage_provider IN ('LOCAL', 'S3', 'R2'))
);
CREATE INDEX idx_product_3d_product ON product_3d_models (product_id);
CREATE INDEX idx_product_3d_variant ON product_3d_models (variant_id);
CREATE UNIQUE INDEX uq_product_3d_active_variant ON product_3d_models (variant_id) WHERE is_active AND variant_id IS NOT NULL;

CREATE TABLE texture_assets (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    model_id         BIGINT         REFERENCES product_3d_models (id) ON DELETE CASCADE,
    variant_id       BIGINT         REFERENCES product_variants (id) ON DELETE CASCADE,
    role             VARCHAR(15)    NOT NULL,
    storage_provider VARCHAR(10)    NOT NULL DEFAULT 'LOCAL',
    storage_key      VARCHAR(500)   NOT NULL,
    mesh_target      VARCHAR(100),
    repeat_u         NUMERIC(8, 3)  NOT NULL DEFAULT 1,
    repeat_v         NUMERIC(8, 3)  NOT NULL DEFAULT 1,
    mime_type        VARCHAR(100),
    size_bytes       BIGINT,
    created_at       TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at       TIMESTAMPTZ    NOT NULL DEFAULT now(),
    CONSTRAINT ck_texture_role CHECK (role IN ('ALBEDO', 'NORMAL', 'ROUGHNESS', 'METALNESS', 'AO', 'EMBROIDERY', 'ALPHA')),
    CONSTRAINT ck_texture_provider CHECK (storage_provider IN ('LOCAL', 'S3', 'R2'))
);
CREATE INDEX idx_texture_assets_model ON texture_assets (model_id);
CREATE INDEX idx_texture_assets_variant ON texture_assets (variant_id);

ALTER TABLE product_variants
    ADD CONSTRAINT fk_product_variants_texture FOREIGN KEY (texture_ref_id) REFERENCES texture_assets (id) ON DELETE SET NULL;
