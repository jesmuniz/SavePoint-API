
package com.savepointbase.service;

import org.springframework.stereotype.Component;

@Component
public class SteamIdValidator {

    public boolean isValid(String steamId) {

        if (steamId == null) {
            return false;
        }

        return steamId.matches("\\d{17}");
    }
}
