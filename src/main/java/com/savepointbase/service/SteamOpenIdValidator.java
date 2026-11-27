
package com.savepointbase.service;

import com.savepointbase.config.SteamAuthConfig;
import org.springframework.stereotype.Component;
import org.springframework.util.MultiValueMap;

import java.net.URI;
import java.util.regex.Pattern;

@Component
public class SteamOpenIdValidator {

    private static final String OPENID_NS =
            "http://specs.openid.net/auth/2.0";

    private static final String STEAM_IDENTITY_PREFIX =
            "https://steamcommunity.com/openid/id/";

    private static final Pattern STEAM_ID_PATTERN =
            Pattern.compile("^7656119\\d{10}$");

    public boolean validate(
            MultiValueMap<String, String> params,
            String expectedReturnTo
    ) {

        String mode = params.getFirst("openid.mode");
        String namespace = params.getFirst("openid.ns");
        String claimedId = params.getFirst("openid.claimed_id");
        String identity = params.getFirst("openid.identity");
        String returnTo = params.getFirst("openid.return_to");
        String responseNonce = params.getFirst("openid.response_nonce");

        if (!"id_res".equals(mode)) return false;
        if (!OPENID_NS.equals(namespace)) return false;

        if (claimedId == null || identity == null) return false;
        if (!claimedId.equals(identity)) return false;

        if (!claimedId.startsWith(STEAM_IDENTITY_PREFIX)) {
            return false;
        }

        String steamId = claimedId.substring(
                STEAM_IDENTITY_PREFIX.length()
        );

        if (!STEAM_ID_PATTERN.matcher(steamId).matches()) {
            return false;
        }

        if (returnTo == null || expectedReturnTo == null) {
            return false;
        }

        if (!returnTo.equals(expectedReturnTo)) {
            return false;
        }

        if (responseNonce == null || responseNonce.isBlank()) {
            return false;
        }

        return true;
    }
}
