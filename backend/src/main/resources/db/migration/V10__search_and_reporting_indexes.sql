-- V10: search and reporting indexes
CREATE INDEX idx_products_fts ON products
    USING GIN (to_tsvector('simple', coalesce(name, '') || ' ' || coalesce(description, '')));
CREATE INDEX idx_products_name_trgm ON products USING GIN (name gin_trgm_ops);
CREATE INDEX idx_users_name_trgm ON users USING GIN ((first_name || ' ' || last_name) gin_trgm_ops);
CREATE INDEX idx_order_items_product ON order_items (product_id);
CREATE INDEX idx_orders_payment_status ON orders (payment_status, placed_at);
CREATE INDEX idx_stock_movements_created ON stock_movements (created_at);
