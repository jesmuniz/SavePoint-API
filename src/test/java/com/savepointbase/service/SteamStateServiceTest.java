
package com.savepointbase.service;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;

import static org.junit.jupiter.api.Assertions.*;

class SteamStateServiceTest {

    private final SteamStateService stateService =
            new SteamStateService();

    @Test
    void shouldAcceptCorrectState() {

        MockHttpSession session = new MockHttpSession();

        String state = stateService.generateState(session);

        boolean result = stateService.validateAndConsumeState(
                session,
                state
        );

        assertTrue(result);
    }

    @Test
    void shouldRejectIncorrectState() {

        MockHttpSession session = new MockHttpSession();

        stateService.generateState(session);

        boolean result = stateService.validateAndConsumeState(
                session,
                "state-incorreto"
        );

        assertFalse(result);
    }

    @Test
    void shouldRejectReusedState() {

        MockHttpSession session = new MockHttpSession();

        String state = stateService.generateState(session);

        boolean firstAttempt = stateService.validateAndConsumeState(
                session,
                state
        );

        boolean secondAttempt = stateService.validateAndConsumeState(
                session,
                state
        );

        assertTrue(firstAttempt);
        assertFalse(secondAttempt);
    }
}
