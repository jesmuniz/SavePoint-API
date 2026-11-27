
package com.savepointbase.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record SteamOwnedGamesResponse(

        @JsonProperty("response")
        SteamOwnedGamesData response

) {

    public record SteamOwnedGamesData(

            @JsonProperty("game_count")
            Integer gameCount,

            @JsonProperty("games")
            List<SteamGameDTO> games

    ) {
    }
}
