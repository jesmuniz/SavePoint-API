
package com.savepointbase.service;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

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

        assertTrue(validator.validate(nonce));
        assertFalse(validator.validate(nonce));
    }

    @Test
    void shouldRejectExpiredNonce() {

        String nonce = createNonce(
                Instant.now().minusSeconds(600)
        );

        assertFalse(validator.validate(nonce));
    }

    @Test
    void shouldRejectNonceTooFarInFuture() {

        String nonce = createNonce(
                Instant.now().plusSeconds(120)
        );

        assertFalse(validator.validate(nonce));
    }

    @Test
    void shouldRejectNullNonce() {
        assertFalse(validator.validate(null));
    }

    @Test
    void shouldRejectBlankNonce() {
        assertFalse(validator.validate("   "));
    }

    @Test
    void shouldRejectShortNonce() {
        assertFalse(validator.validate("short"));
    }

    @Test
    void shouldRejectInvalidTimestamp() {

        String nonce = "invalid-timestamp-test-nonce-123";

        assertFalse(validator.validate(nonce));
    }

    @Test
    void shouldAcceptOnlyOneConcurrentAttempt() throws Exception {

        String nonce = createNonce(Instant.now());

        try (ExecutorService executor =
                     Executors.newFixedThreadPool(2)) {

            CountDownLatch start = new CountDownLatch(1);

            Future<Boolean> first = executor.submit(() -> {
                start.await();
                return validator.validate(nonce);
            });

            Future<Boolean> second = executor.submit(() -> {
                start.await();
                return validator.validate(nonce);
            });

            start.countDown();

            boolean firstResult = first.get();
            boolean secondResult = second.get();

            assertNotEquals(
                    firstResult,
                    secondResult,
                    "Somente uma tentativa simultânea deve ser aceita."
            );
        }
    }
}
