
package com.savepointbase.service;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class SteamNonceValidator {

    private static final long MAX_AGE_SECONDS = 300;
    private static final long CLOCK_TOLERANCE_SECONDS = 60;

    private final ConcurrentMap<String, Instant> usedNonces =
            new ConcurrentHashMap<>();

    public boolean validate(String nonce) {

        if (nonce == null || nonce.isBlank() || nonce.length() < 20) {
            return false;
        }

        try {
            Instant now = Instant.now();

            // Remove nonces que já perderam a validade.
            usedNonces.entrySet().removeIf(
                    entry -> now.isAfter(entry.getValue())
            );

            String timestampPart = nonce.substring(0, 20);

            Instant nonceInstant = Instant.parse(timestampPart);

            long difference = now.getEpochSecond()
                    - nonceInstant.getEpochSecond();

            if (difference < -CLOCK_TOLERANCE_SECONDS
                    || difference > MAX_AGE_SECONDS) {
                return false;
            }

            // Mantém o nonce bloqueado até depois de sua validade.
            Instant expiration = nonceInstant.plusSeconds(
                    MAX_AGE_SECONDS + CLOCK_TOLERANCE_SECONDS
            );

            // putIfAbsent impede reutilização mesmo em chamadas simultâneas.
            return usedNonces.putIfAbsent(nonce, expiration) == null;

        } catch (Exception exception) {
            return false;
        }
    }
}
