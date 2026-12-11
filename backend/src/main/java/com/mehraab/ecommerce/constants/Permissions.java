package com.mehraab.ecommerce.constants;

/**
 * Permission codes (seeded in Flyway V11) as compile-time constants for use in
 * {@code @PreAuthorize("hasAuthority(T(...Permissions).X)")} expressions.
 */
public final class Permissions {

    public static final String PRODUCT_VIEW = "PRODUCT_VIEW";
    public static final String PRODUCT_CREATE = "PRODUCT_CREATE";
    public static final String PRODUCT_UPDATE = "PRODUCT_UPDATE";
    public static final String PRODUCT_DELETE = "PRODUCT_DELETE";
    public static final String INVENTORY_VIEW = "INVENTORY_VIEW";
    public static final String INVENTORY_UPDATE = "INVENTORY_UPDATE";
    public static final String ORDER_VIEW = "ORDER_VIEW";
    public static final String ORDER_UPDATE = "ORDER_UPDATE";
    public static final String ORDER_CANCEL = "ORDER_CANCEL";
    public static final String CUSTOMER_VIEW = "CUSTOMER_VIEW";
    public static final String CUSTOMER_UPDATE = "CUSTOMER_UPDATE";
    public static final String REPORT_VIEW = "REPORT_VIEW";
    public static final String USER_MANAGE = "USER_MANAGE";
    public static final String ROLE_MANAGE = "ROLE_MANAGE";
    public static final String SETTINGS_MANAGE = "SETTINGS_MANAGE";
    public static final String SETTINGS_PAYMENT_MANAGE = "SETTINGS_PAYMENT_MANAGE";
    public static final String COUPON_MANAGE = "COUPON_MANAGE";
    public static final String PROMOTION_MANAGE = "PROMOTION_MANAGE";
    public static final String REVIEW_MODERATE = "REVIEW_MODERATE";
    public static final String RETURN_MANAGE = "RETURN_MANAGE";
    public static final String REFUND_APPROVE = "REFUND_APPROVE";
    public static final String SHIPPING_MANAGE = "SHIPPING_MANAGE";
    public static final String AUDIT_VIEW = "AUDIT_VIEW";

    private Permissions() {
    }
}
