package com.socsentinel;

import com.socsentinel.security.JwtProperties;
import com.socsentinel.security.JwtService;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private JwtService createService(String secret, long expirationMs) {
        JwtProperties props = new JwtProperties();
        props.setSecret(secret);
        props.setExpirationMs(expirationMs);
        return new JwtService(props);
    }

    @Test
    @DisplayName("Generates valid HS256 JWT containing username, roles, and jti")
    void generateAndParseValidToken() {
        JwtService jwtService = createService(
                "unit-test-secret-key-at-least-64-bytes-long-for-hs256-signing-123456",
                60_000L
        );

        String token = jwtService.generateToken("analyst1", List.of("SOC_ANALYST_L1"));
        assertThat(jwtService.isValid(token)).isTrue();

        Claims claims = jwtService.parseAndValidate(token);
        assertThat(jwtService.extractUsername(claims)).isEqualTo("analyst1");
        assertThat(jwtService.extractRoles(claims)).containsExactly("SOC_ANALYST_L1");
        assertThat(jwtService.extractTokenId(claims)).isNotBlank();
    }

    @Test
    @DisplayName("Rejects tampered and expired tokens")
    void rejectTamperedAndExpiredTokens() {
        JwtService jwtService = createService(
                "unit-test-secret-key-at-least-64-bytes-long-for-hs256-signing-123456",
                -1000L
        );

        String expiredToken = jwtService.generateToken("analyst1", List.of("SOC_ANALYST_L1"));
        assertThat(jwtService.isValid(expiredToken)).isFalse();
        assertThat(jwtService.isValid(expiredToken + "tampered")).isFalse();
    }

    @Test
    @DisplayName("Refuses to initialize with a secret shorter than 32 bytes")
    void rejectShortSecret() {
        assertThatThrownBy(() -> createService("too-short", 60_000L))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("32 bytes");
    }
}
