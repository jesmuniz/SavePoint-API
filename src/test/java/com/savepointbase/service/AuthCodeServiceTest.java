
package com.savepointbase.service;

import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;

class AuthCodeServiceTest {

    private final AuthCodeService authCodeService =
            new AuthCodeService();

    @Test
    void shouldGenerateCode() {
        UUID userId = UUID.randomUUID();

        String code = authCodeService.generateCode(userId);

        assertNotNull(code);
        assertEquals(43, code.length());
        assertTrue(code.matches("^[A-Za-z0-9_-]{43}$"));
    }

    @Test
    void shouldGenerateDifferentCodes() {
        UUID userId = UUID.randomUUID();

        String firstCode = authCodeService.generateCode(userId);
        String secondCode = authCodeService.generateCode(userId);

        assertNotEquals(firstCode, secondCode);
    }

    @Test
    void shouldConsumeValidCode() {
        UUID userId = UUID.randomUUID();

        String code = authCodeService.generateCode(userId);

        Optional<UUID> result =
                authCodeService.consumeCode(code);

        assertTrue(result.isPresent());
        assertEquals(userId, result.get());
    }

    @Test
    void shouldRejectReusedCode() {
        UUID userId = UUID.randomUUID();

        String code = authCodeService.generateCode(userId);

        Optional<UUID> firstAttempt =
                authCodeService.consumeCode(code);

        Optional<UUID> secondAttempt =
                authCodeService.consumeCode(code);

        assertTrue(firstAttempt.isPresent());
        assertFalse(secondAttempt.isPresent());
    }

    @Test
    void shouldRejectUnknownCode() {
        Optional<UUID> result =
                authCodeService.consumeCode("codigo-inexistente");

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldRejectNullCode() {
        assertTrue(authCodeService.consumeCode(null).isEmpty());
    }

    @Test
    void shouldRejectBlankCode() {
        assertTrue(authCodeService.consumeCode("   ").isEmpty());
    }

    @Test
    void shouldAllowOnlyOneConcurrentConsumption() throws Exception {
        UUID userId = UUID.randomUUID();
        String code = authCodeService.generateCode(userId);

        try (ExecutorService executor =
                     Executors.newFixedThreadPool(2)) {

            CountDownLatch start = new CountDownLatch(1);

            Future<Optional<UUID>> first = executor.submit(() -> {
                start.await();
                return authCodeService.consumeCode(code);
            });

            Future<Optional<UUID>> second = executor.submit(() -> {
                start.await();
                return authCodeService.consumeCode(code);
            });

            start.countDown();

            Optional<UUID> firstResult = first.get();
            Optional<UUID> secondResult = second.get();

            assertNotEquals(
                    firstResult.isPresent(),
                    secondResult.isPresent(),
                    "Somente uma tentativa simultânea deve consumir o código."
            );
        }
    }
}
