
package com.savepointbase.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SteamAuthConfig {

    public static final String OPENID_URL =
            "https://steamcommunity.com/openid/login";

    @Value("${steam.auth.realm}")
    private String realm;

    @Value("${steam.auth.return-url}")
    private String returnUrl;

    public String getRealm() {
        return realm;
    }

    public String getReturnUrl() {
        return returnUrl;
    }
}
