
package com.savepointbase.service;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;

class SteamStateServiceTest {

    private final SteamStateService stateService =
            new SteamStateService();

    @Test
    void shouldAcceptCorrectState() {

        MockHttpSession session = new MockHttpSession();

        String state = stateService.generateState(session);

        assertTrue(
                stateService.validateAndConsumeState(session, state)
        );
    }

    @Test
    void shouldRejectIncorrectState() {

        MockHttpSession session = new MockHttpSession();

        stateService.generateState(session);

        assertFalse(
                stateService.validateAndConsumeState(
                        session,
                        "state-incorreto"
                )
        );
    }

    @Test
    void shouldRejectReusedState() {

        MockHttpSession session = new MockHttpSession();

        String state = stateService.generateState(session);

        assertTrue(
                stateService.validateAndConsumeState(session, state)
        );

        assertFalse(
                stateService.validateAndConsumeState(session, state)
        );
    }

    @Test
    void shouldRejectNullState() {

        MockHttpSession session = new MockHttpSession();

        stateService.generateState(session);

        assertFalse(
                stateService.validateAndConsumeState(session, null)
        );
    }

    @Test
    void shouldRejectBlankState() {

        MockHttpSession session = new MockHttpSession();

        stateService.generateState(session);

        assertFalse(
                stateService.validateAndConsumeState(session, "   ")
        );
    }

    @Test
    void shouldRejectStateWithoutStoredValue() {

        MockHttpSession session = new MockHttpSession();

        assertFalse(
                stateService.validateAndConsumeState(
                        session,
                        "state-qualquer"
                )
        );
    }

    @Test
    void shouldRejectExpiredState() {

        MockHttpSession session = new MockHttpSession();

        String state = stateService.generateState(session);

        session.setAttribute(
                "STEAM_AUTH_STATE_TIME",
                System.currentTimeMillis() / 1000 - 600
        );

        assertFalse(
                stateService.validateAndConsumeState(session, state)
        );
    }

    @Test
    void shouldAcceptOnlyOneConcurrentAttempt() throws Exception {

        MockHttpSession session = new MockHttpSession();

        String state = stateService.generateState(session);

        try (ExecutorService executor =
                     Executors.newFixedThreadPool(2)) {

            CountDownLatch start = new CountDownLatch(1);

            Future<Boolean> first = executor.submit(() -> {
                start.await();
                return stateService.validateAndConsumeState(
                        session,
                        state
                );
            });

            Future<Boolean> second = executor.submit(() -> {
                start.await();
                return stateService.validateAndConsumeState(
                        session,
                        state
                );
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
