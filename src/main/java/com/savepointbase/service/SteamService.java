
package com.savepointbase.service;

import com.savepointbase.config.SteamConfig;
import com.savepointbase.dto.SteamOwnedGamesResponse;
import com.savepointbase.service.SteamIdValidator;

import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;

@Service
public class SteamService {

    private final SteamConfig steamConfig;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final SteamIdValidator steamIdValidator;

    public SteamService(
            SteamConfig steamConfig,
            ObjectMapper objectMapper,
            SteamIdValidator steamIdValidator
    ) {
        this.steamConfig = steamConfig;
        this.objectMapper = objectMapper;
        this.steamIdValidator = steamIdValidator;

        SimpleClientHttpRequestFactory requestFactory =
                new SimpleClientHttpRequestFactory();

        requestFactory.setConnectTimeout(Duration.ofSeconds(5));
        requestFactory.setReadTimeout(Duration.ofSeconds(10));

        this.restClient = RestClient.builder()
                .requestFactory(requestFactory)
                .build();
    }

    public SteamOwnedGamesResponse getOwnedGames(String steamId) {

        if (!steamIdValidator.isValid(steamId)) {
            throw new IllegalArgumentException(
                    "Steam ID inválido."
            );
        }

        if (steamConfig.getApiKey() == null ||
                steamConfig.getApiKey().isBlank()) {
            throw new IllegalStateException(
                    "A chave da API da Steam não está configurada."
            );
        }

        try {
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

            if (body == null || body.isBlank()) {
                throw new IllegalStateException(
                        "A Steam retornou uma resposta vazia."
                );
            }

            return objectMapper.readValue(
                    body,
                    SteamOwnedGamesResponse.class
            );

        } catch (RestClientException exception) {
            throw new IllegalStateException(
                    "Não foi possível consultar a biblioteca da Steam."
            );

        } catch (JacksonException exception) {
            throw new IllegalStateException(
                    "Não foi possível interpretar a resposta da Steam."
            );
        }
    }
}
