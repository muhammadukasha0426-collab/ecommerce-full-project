package com.mehraab.ecommerce.constants;

public final class SecurityConstants {

    public static final String BEARER_PREFIX = "Bearer ";
    public static final String REQUEST_ID_HEADER = "X-Request-Id";
    public static final String MDC_REQUEST_ID = "requestId";

    /** Authority prefix carrying the principal type (STAFF / CUSTOMER) for path-level rules. */
    public static final String TYPE_AUTHORITY_PREFIX = "TYPE_";
    public static final String AUTHORITY_STAFF = "TYPE_STAFF";
    public static final String AUTHORITY_CUSTOMER = "TYPE_CUSTOMER";
    public static final String ROLE_PREFIX = "ROLE_";

    /** Request attribute set by the JWT filter when a presented token has expired. */
    public static final String ATTR_AUTH_ERROR = "mehraab.auth.error";

    public static final String CLAIM_TYPE = "type";
    public static final String CLAIM_ROLES = "roles";
    public static final String CLAIM_PERMS = "perms";

    private SecurityConstants() {
    }
}
