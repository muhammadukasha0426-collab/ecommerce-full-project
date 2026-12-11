# Security Audit Summary

- **Authentication**: Stateless HS256 JWT access tokens (15m TTL) + HttpOnly `mehraab_rt` refresh cookie with rotation and family revocation on reuse.
- **Authorization**: Backend-enforced `@PreAuthorize("hasAuthority('...')")` on all admin endpoints + `TYPE_STAFF` / `TYPE_CUSTOMER` path separation in `SecurityConfig`.
- **Passwords**: BCrypt (strength 12); never returned in DTOs.
- **Uploads**: Magic-byte validation + size limits (`IMAGE` 8 MB, `VIDEO` 50 MB, `MODEL_3D` 15 MB, `TEXTURE` 4 MB) + path traversal protection in `LocalStorageProvider`.
- **Error Handling**: Standardized `ErrorResponse` envelope; stack traces and internal messages suppressed.
