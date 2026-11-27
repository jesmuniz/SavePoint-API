
package com.savepointbase.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record SteamGameDTO(

        @JsonProperty("appid")
        Integer appId,

        @JsonProperty("name")
        String name,

        @JsonProperty("playtime_forever")
        Integer playtimeForeverMinutes,

        @JsonProperty("img_icon_url")
        String imageIconHash,

        @JsonProperty("rtime_last_played")
        Long lastPlayedEpochSeconds

) {
}
