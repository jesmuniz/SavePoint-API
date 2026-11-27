
package com.savepointbase.service;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.*;

class SteamNonceValidatorTest {

    private final SteamNonceValidator validator =
            new SteamNonceValidator();

    private String createNonce(Instant instant) {

        String timestamp = DateTimeFormatter
                .ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'")
                .withZone(ZoneOffset.UTC)
                .format(instant);

        return timestamp + "test-nonce-123";
    }

    @Test
    void shouldAcceptNonceOnlyOnce() {

        String nonce = createNonce(Instant.now());

        boolean firstAttempt = validator.validate(nonce);
        boolean secondAttempt = validator.validate(nonce);

        assertTrue(firstAttempt,
                "O primeiro uso do Nonce deveria ser aceito.");

        assertFalse(secondAttempt,
                "O segundo uso do mesmo Nonce deveria ser rejeitado.");
    }

    @Test
    void shouldRejectExpiredNonce() {

        Instant expiredTime = Instant.now().minusSeconds(600);

        String nonce = createNonce(expiredTime);

        assertFalse(validator.validate(nonce),
                "Um Nonce expirado deveria ser rejeitado.");
    }

    @Test
    void shouldRejectNonceTooFarInFuture() {

        Instant futureTime = Instant.now().plusSeconds(120);

        String nonce = createNonce(futureTime);

        assertFalse(validator.validate(nonce),
                "Um Nonce muito à frente deveria ser rejeitado.");
    }
}
