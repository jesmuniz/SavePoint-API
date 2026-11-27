
package com.savepointbase.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SteamConfig {

    @Value("${steam.api.key}")
    private String apiKey;

    public String getApiKey() {
        return apiKey;
    }
}
