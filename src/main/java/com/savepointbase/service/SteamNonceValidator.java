
package com.savepointbase.service;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SteamNonceValidator {

    private static final long MAX_AGE_SECONDS = 300;
    private static final long CLOCK_TOLERANCE_SECONDS = 60;

    private final Set<String> usedNonces =
            ConcurrentHashMap.newKeySet();

    public boolean validate(String nonce) {

        if (nonce == null || nonce.isBlank() || nonce.length() < 20) {
            return false;
        }

        try {
            String timestampPart = nonce.substring(0, 20);

            Instant nonceInstant = Instant.parse(timestampPart);
            Instant now = Instant.now();

            long difference = now.getEpochSecond()
                    - nonceInstant.getEpochSecond();

            if (difference < -CLOCK_TOLERANCE_SECONDS
                    || difference > MAX_AGE_SECONDS) {
                return false;
            }

            return usedNonces.add(nonce);

        } catch (Exception exception) {
            return false;
        }
    }
}
