
package com.savepointbase.service;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.ArrayList;

@Service
public class SteamOpenIdService {

    private final RestClient restClient;

    public SteamOpenIdService() {
        this.restClient = RestClient.create();
    }

    public boolean validateResponse(
            MultiValueMap<String, String> params
    ) {

        if (params == null || params.isEmpty()) {
            return false;
        }

        try {
            LinkedMultiValueMap<String, String> verificationParams =
                    new LinkedMultiValueMap<>();

            params.forEach((key, values) ->
                    verificationParams.put(key, new ArrayList<>(values))
            );

            verificationParams.set(
                    "openid.mode",
                    "check_authentication"
            );

            String response = restClient.post()
                    .uri("https://steamcommunity.com/openid/login")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(verificationParams)
                    .retrieve()
                    .body(String.class);

            return response != null &&
                    response.lines()
                            .anyMatch(line -> line.trim().equals("is_valid:true"));

        } catch (RestClientException exception) {
            // Falha na comunicação: a autenticação não será aceita.
            return false;
        }
    }
}
