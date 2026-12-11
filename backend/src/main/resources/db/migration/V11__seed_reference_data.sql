-- V11: reference seed data only (no products, customers, passwords or sales)
INSERT INTO warehouses (code, name, country, priority, is_default, is_active)
VALUES ('MAIN', 'Main Warehouse', 'PK', 0, TRUE, TRUE);

INSERT INTO payment_methods (code, display_name, gateway_code, is_active, sort_order)
VALUES ('COD', 'Cash on Delivery', 'COD', TRUE, 0);

INSERT INTO sizes (code, label, sort_order) VALUES
    ('XS', 'Extra Small', 1), ('S', 'Small', 2), ('M', 'Medium', 3),
    ('L', 'Large', 4), ('XL', 'Extra Large', 5), ('XXL', 'Double Extra Large', 6),
    ('FREE', 'Free Size', 7);

INSERT INTO store_settings (setting_key, setting_value, value_type, group_name) VALUES
    ('store.currency', 'PKR', 'STRING', 'store'),
    ('store.name', 'MEHRAAB', 'STRING', 'store'),
    ('store.country', 'PK', 'STRING', 'store');

INSERT INTO roles (code, name, description, is_system) VALUES
    ('SUPER_ADMIN', 'Super Admin', 'Unrestricted access to every operation', TRUE),
    ('ADMIN', 'Admin', 'Full operational access except staff management and payment settings', TRUE),
    ('MANAGER', 'Manager', 'Manages catalog, inventory, orders and marketing', TRUE),
    ('PRODUCT_MANAGER', 'Product Manager', 'Manages the product catalog', TRUE),
    ('INVENTORY_MANAGER', 'Inventory Manager', 'Manages stock levels', TRUE),
    ('ORDER_MANAGER', 'Order Manager', 'Manages orders, shipping and returns', TRUE),
    ('CUSTOMER_SUPPORT', 'Customer Support', 'Handles customer orders, returns and reviews', TRUE),
    ('CUSTOMER', 'Customer', 'Storefront customer; access to own data only', TRUE);

INSERT INTO permissions (code, module, description) VALUES
    ('PRODUCT_VIEW', 'product', 'View products'),
    ('PRODUCT_CREATE', 'product', 'Create products and variants'),
    ('PRODUCT_UPDATE', 'product', 'Update products, variants, media and 3D assets'),
    ('PRODUCT_DELETE', 'product', 'Delete or archive products'),
    ('INVENTORY_VIEW', 'inventory', 'View stock levels and movements'),
    ('INVENTORY_UPDATE', 'inventory', 'Adjust stock and manage warehouses'),
    ('ORDER_VIEW', 'order', 'View orders'),
    ('ORDER_UPDATE', 'order', 'Update order status and fulfilment'),
    ('ORDER_CANCEL', 'order', 'Cancel orders'),
    ('CUSTOMER_VIEW', 'customer', 'View customers'),
    ('CUSTOMER_UPDATE', 'customer', 'Update customer status'),
    ('COUPON_MANAGE', 'marketing', 'Manage coupons'),
    ('PROMOTION_MANAGE', 'marketing', 'Manage promotions and banners'),
    ('REVIEW_MODERATE', 'review', 'Moderate reviews'),
    ('RETURN_MANAGE', 'order', 'Manage return requests'),
    ('REFUND_APPROVE', 'payment', 'Approve and process refunds'),
    ('SHIPPING_MANAGE', 'shipping', 'Manage shipping zones, rates, couriers and shipments'),
    ('REPORT_VIEW', 'analytics', 'View dashboards and reports'),
    ('AUDIT_VIEW', 'auditlog', 'View audit logs'),
    ('USER_MANAGE', 'user', 'Manage staff accounts'),
    ('ROLE_MANAGE', 'role', 'Manage roles and permissions'),
    ('SETTINGS_MANAGE', 'settings', 'Manage store and shipping settings'),
    ('SETTINGS_PAYMENT_MANAGE', 'settings', 'Manage payment settings');

-- SUPER_ADMIN: everything
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r CROSS JOIN permissions p WHERE r.code = 'SUPER_ADMIN';

-- ADMIN: everything except staff/role management and payment settings
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r CROSS JOIN permissions p
WHERE r.code = 'ADMIN' AND p.code NOT IN ('USER_MANAGE', 'ROLE_MANAGE', 'SETTINGS_PAYMENT_MANAGE');

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r JOIN permissions p ON p.code IN (
    'PRODUCT_VIEW', 'PRODUCT_CREATE', 'PRODUCT_UPDATE', 'PRODUCT_DELETE',
    'INVENTORY_VIEW', 'INVENTORY_UPDATE', 'ORDER_VIEW', 'ORDER_UPDATE', 'ORDER_CANCEL',
    'COUPON_MANAGE', 'PROMOTION_MANAGE', 'REVIEW_MODERATE', 'REPORT_VIEW')
WHERE r.code = 'MANAGER';

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r JOIN permissions p ON p.code IN (
    'PRODUCT_VIEW', 'PRODUCT_CREATE', 'PRODUCT_UPDATE', 'PRODUCT_DELETE', 'INVENTORY_VIEW')
WHERE r.code = 'PRODUCT_MANAGER';

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r JOIN permissions p ON p.code IN (
    'INVENTORY_VIEW', 'INVENTORY_UPDATE', 'PRODUCT_VIEW')
WHERE r.code = 'INVENTORY_MANAGER';

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r JOIN permissions p ON p.code IN (
    'ORDER_VIEW', 'ORDER_UPDATE', 'ORDER_CANCEL', 'CUSTOMER_VIEW', 'RETURN_MANAGE',
    'SHIPPING_MANAGE', 'INVENTORY_VIEW', 'PRODUCT_VIEW')
WHERE r.code = 'ORDER_MANAGER';

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r JOIN permissions p ON p.code IN (
    'ORDER_VIEW', 'ORDER_UPDATE', 'CUSTOMER_VIEW', 'REVIEW_MODERATE', 'RETURN_MANAGE', 'PRODUCT_VIEW')
WHERE r.code = 'CUSTOMER_SUPPORT';
