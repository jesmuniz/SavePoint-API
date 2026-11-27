
package com.savepointbase.controller;

import com.savepointbase.dto.SteamOwnedGamesResponse;
import com.savepointbase.model.User;
import com.savepointbase.service.SteamService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/steam")
public class SteamController {

    private final SteamService steamService;

    public SteamController(SteamService steamService) {
        this.steamService = steamService;
    }

    @GetMapping("/games")
    public SteamOwnedGamesResponse getOwnedGames(
            @AuthenticationPrincipal User user
    ) {
        return steamService.getOwnedGames(user.getSteamId());
    }
}
