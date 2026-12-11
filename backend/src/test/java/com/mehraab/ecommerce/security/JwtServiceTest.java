package com.mehraab.ecommerce.security;

import com.mehraab.ecommerce.config.JwtProperties;
import com.mehraab.ecommerce.enums.ErrorCode;
import com.mehraab.ecommerce.enums.UserType;
import com.mehraab.ecommerce.exception.AuthenticationFailedException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String SECRET = "test-only-secret-0123456789-0123456789-0123456789";

    @Test
    void generatesAndParsesValidToken() {
        Clock clock = Clock.fixed(Instant.parse("2026-01-01T10:00:00Z"), ZoneOffset.UTC);
        JwtService jwtService = new JwtService(
                new JwtProperties(SECRET, "mehraab-test", Duration.ofMinutes(15), Duration.ofDays(7)), clock);

        UserPrincipal principal = UserPrincipal.fromClaims(42L, UserType.STAFF,
                Set.of("ADMIN"), Set.of("PRODUCT_VIEW", "ORDER_VIEW"));

        String token = jwtService.generateAccessToken(principal);
        UserPrincipal parsed = jwtService.parseAccessToken(token);

        assertThat(parsed.getId()).isEqualTo(42L);
        assertThat(parsed.getUserType()).isEqualTo(UserType.STAFF);
        assertThat(parsed.getRoles()).containsExactly("ADMIN");
        assertThat(parsed.getPermissions()).containsExactlyInAnyOrder("PRODUCT_VIEW", "ORDER_VIEW");
    }

    @Test
    void rejectsExpiredTokenWithTokenExpiredCode() {
        Instant issuedAt = Instant.parse("2026-01-01T10:00:00Z");
        JwtProperties props = new JwtProperties(SECRET, "mehraab-test", Duration.ofMinutes(5), Duration.ofDays(7));
        JwtService issuer = new JwtService(props, Clock.fixed(issuedAt, ZoneOffset.UTC));
        JwtService verifier = new JwtService(props, Clock.fixed(issuedAt.plus(Duration.ofMinutes(6)), ZoneOffset.UTC));

        String token = issuer.generateAccessToken(
                UserPrincipal.fromClaims(1L, UserType.CUSTOMER, Set.of("CUSTOMER"), Set.of()));

        assertThatThrownBy(() -> verifier.parseAccessToken(token))
                .isInstanceOf(AuthenticationFailedException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.TOKEN_EXPIRED);
    }

    @Test
    void rejectsTamperedToken() {
        Clock clock = Clock.fixed(Instant.parse("2026-01-01T10:00:00Z"), ZoneOffset.UTC);
        JwtService jwtService = new JwtService(
                new JwtProperties(SECRET, "mehraab-test", Duration.ofMinutes(15), Duration.ofDays(7)), clock);

        assertThatThrownBy(() -> jwtService.parseAccessToken("not.a.valid.jwt"))
                .isInstanceOf(AuthenticationFailedException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.UNAUTHENTICATED);
    }
}
