
package com.savepointbase.service;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String SECRET =
            Base64.getEncoder().encodeToString(
                    "01234567890123456789012345678901"
                            .getBytes(StandardCharsets.UTF_8)
            );

    private static final String OTHER_SECRET =
            Base64.getEncoder().encodeToString(
                    "abcdefghijklmnopqrstuvwxyz123456"
                            .getBytes(StandardCharsets.UTF_8)
            );

    private static final long EXPIRATION = 900_000;

    private final JwtService jwtService =
            new JwtService(SECRET, EXPIRATION);

    @Test
    void shouldGenerateToken() {
        UUID userId = UUID.randomUUID();

        String token = jwtService.generateToken(userId);

        assertNotNull(token);
        assertFalse(token.isBlank());
        assertEquals(3, token.split("\\.").length);
    }

    @Test
    void shouldExtractCorrectUserId() {
        UUID userId = UUID.randomUUID();

        String token = jwtService.generateToken(userId);

        UUID extractedUserId = jwtService.extractUserId(token);

        assertEquals(userId, extractedUserId);
    }

    @Test
    void shouldAcceptValidToken() {
        UUID userId = UUID.randomUUID();

        String token = jwtService.generateToken(userId);

        assertTrue(jwtService.isTokenValid(token));
    }

    @Test
    void shouldRejectTamperedToken() {
        UUID userId = UUID.randomUUID();

        String token = jwtService.generateToken(userId);

        String tamperedToken = token.substring(0, token.length() - 1)
                + (token.endsWith("a") ? "b" : "a");

        assertFalse(jwtService.isTokenValid(tamperedToken));
    }

    @Test
    void shouldRejectTokenSignedWithAnotherSecret() {
        UUID userId = UUID.randomUUID();

        String token = jwtService.generateToken(userId);

        JwtService otherJwtService =
                new JwtService(OTHER_SECRET, EXPIRATION);

        assertFalse(otherJwtService.isTokenValid(token));
    }

    @Test
    void shouldRejectExpiredToken() {
        UUID userId = UUID.randomUUID();

        JwtService expiredJwtService =
                new JwtService(SECRET, -1_000);

        String token = expiredJwtService.generateToken(userId);

        assertFalse(expiredJwtService.isTokenValid(token));
    }

    @Test
    void shouldRejectMalformedToken() {
        assertFalse(jwtService.isTokenValid("token-invalido"));
    }

    @Test
    void shouldRejectNullToken() {
        assertFalse(jwtService.isTokenValid(null));
    }

    @Test
    void shouldRejectInvalidSecret() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new JwtService("chave-invalida", EXPIRATION)
        );
    }
}
