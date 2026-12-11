package com.mehraab.ecommerce.security;

import com.mehraab.ecommerce.constants.SecurityConstants;
import com.mehraab.ecommerce.config.JwtProperties;
import com.mehraab.ecommerce.enums.ErrorCode;
import com.mehraab.ecommerce.enums.UserType;
import com.mehraab.ecommerce.exception.AuthenticationFailedException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Component;

/** Issues and validates HS256 access tokens. Claims: sub, type, roles, perms, iss, iat, exp, jti. */
@Component
public class JwtService {

    private final JwtProperties properties;
    private final Clock clock;
    private final SecretKey key;

    public JwtService(JwtProperties properties, Clock clock) {
        this.properties = properties;
        this.clock = clock;
        this.key = Keys.hmacShaKeyFor(properties.secret().getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(UserPrincipal principal) {
        Instant now = clock.instant();
        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .issuer(properties.issuer())
                .subject(String.valueOf(principal.getId()))
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(properties.accessTokenTtl())))
                .claim(SecurityConstants.CLAIM_TYPE, principal.getUserType().name())
                .claim(SecurityConstants.CLAIM_ROLES, principal.getRoles().stream().sorted().toList())
                .claim(SecurityConstants.CLAIM_PERMS, principal.getPermissions().stream().sorted().toList())
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    public long accessTokenTtlSeconds() {
        return properties.accessTokenTtl().toSeconds();
    }

    /**
     * Validates signature, issuer and expiry.
     *
     * @throws AuthenticationFailedException {@code TOKEN_EXPIRED} for expired tokens, {@code UNAUTHENTICATED} otherwise
     */
    public UserPrincipal parseAccessToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .requireIssuer(properties.issuer())
                    .clock(() -> Date.from(clock.instant()))
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return UserPrincipal.fromClaims(
                    Long.valueOf(claims.getSubject()),
                    UserType.valueOf(claims.get(SecurityConstants.CLAIM_TYPE, String.class)),
                    stringList(claims.get(SecurityConstants.CLAIM_ROLES)),
                    stringList(claims.get(SecurityConstants.CLAIM_PERMS)));
        } catch (ExpiredJwtException e) {
            throw new AuthenticationFailedException(ErrorCode.TOKEN_EXPIRED, "Access token has expired");
        } catch (JwtException | IllegalArgumentException e) {
            throw new AuthenticationFailedException("Invalid access token");
        }
    }

    private static List<String> stringList(Object value) {
        if (value instanceof List<?> list) {
            return list.stream().map(String::valueOf).toList();
        }
        return List.of();
    }
}
