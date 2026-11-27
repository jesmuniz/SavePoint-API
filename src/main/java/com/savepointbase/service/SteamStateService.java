
package com.savepointbase.service;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;

@Service
public class SteamStateService {

    private static final String STATE_ATTRIBUTE = "STEAM_AUTH_STATE";
    private static final String TIME_ATTRIBUTE = "STEAM_AUTH_STATE_TIME";

    private static final long EXPIRATION_SECONDS = 300;

    private final SecureRandom secureRandom = new SecureRandom();

    public String generateState(HttpSession session) {

        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        String state = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        synchronized (session) {
            session.setAttribute(STATE_ATTRIBUTE, state);
            session.setAttribute(
                    TIME_ATTRIBUTE,
                    Instant.now().getEpochSecond()
            );
        }

        return state;
    }

    public boolean validateAndConsumeState(
            HttpSession session,
            String receivedState
    ) {

        if (session == null ||
                receivedState == null ||
                receivedState.isBlank()) {
            return false;
        }

        synchronized (session) {

            String storedState =
                    (String) session.getAttribute(STATE_ATTRIBUTE);

            Long storedTime =
                    (Long) session.getAttribute(TIME_ATTRIBUTE);

            // Consome o state antes de validar.
            session.removeAttribute(STATE_ATTRIBUTE);
            session.removeAttribute(TIME_ATTRIBUTE);

            if (storedState == null || storedTime == null) {
                return false;
            }

            long elapsed = Instant.now().getEpochSecond() - storedTime;

            if (elapsed < 0 || elapsed > EXPIRATION_SECONDS) {
                return false;
            }

            return MessageDigest.isEqual(
                    storedState.getBytes(StandardCharsets.UTF_8),
                    receivedState.getBytes(StandardCharsets.UTF_8)
            );
        }
    }
}
