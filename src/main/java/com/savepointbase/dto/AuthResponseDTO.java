
package com.savepointbase.dto;

import java.util.UUID;

public record AuthResponseDTO(
        UUID userId,
        String steamId,
        String accessToken,
        String tokenType,
        long expiresIn
) {
}
