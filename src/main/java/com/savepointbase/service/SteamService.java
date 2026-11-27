
package com.savepointbase.service;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import com.savepointbase.config.SteamConfig;
import com.savepointbase.dto.SteamOwnedGamesResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class SteamService {

    private final SteamConfig steamConfig;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public SteamService(
            SteamConfig steamConfig,
            ObjectMapper objectMapper
    ) {
        this.steamConfig = steamConfig;
        this.objectMapper = objectMapper;
        this.restClient = RestClient.create();
    }

    public SteamOwnedGamesResponse getOwnedGames(String steamId) {

        String body = restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .scheme("https")
                        .host("api.steampowered.com")
                        .path("/IPlayerService/GetOwnedGames/v1/")
                        .queryParam("key", steamConfig.getApiKey())
                        .queryParam("steamid", steamId)
                        .queryParam("include_appinfo", true)
                        .queryParam("include_played_free_games", true)
                        .build())
                .retrieve()
                .body(String.class);

        System.out.println("===== RESPOSTA BRUTA DA STEAM =====");
        System.out.println(body);
        System.out.println("===================================");

        try {
            return objectMapper.readValue(
                    body,
                    SteamOwnedGamesResponse.class
            );
        } catch (JacksonException e) {
            throw new IllegalStateException(
                    "Não foi possível interpretar a resposta da Steam.",
                    e
            );
        }
    }
}
