
package com.savepointbase.service;

import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthCodeService {

    private static final long EXPIRATION_SECONDS = 60;

    private final SecureRandom secureRandom = new SecureRandom();

    private final ConcurrentHashMap<String, AuthCodeData> codes =
            new ConcurrentHashMap<>();

    public String generateCode(UUID userId) {

        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        String code = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        Instant expiration = Instant.now()
                .plusSeconds(EXPIRATION_SECONDS);

        codes.put(code, new AuthCodeData(userId, expiration));

        return code;
    }

    public Optional<UUID> consumeCode(String code) {

        if (code == null || code.isBlank()) {
            return Optional.empty();
        }

        AuthCodeData data = codes.remove(code);

        if (data == null) {
            return Optional.empty();
        }

        if (Instant.now().isAfter(data.expiration())) {
            return Optional.empty();
        }

        return Optional.of(data.userId());
    }

    private record AuthCodeData(
            UUID userId,
            Instant expiration
    ) {
    }
}
