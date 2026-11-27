
package com.savepointbase.controller;

import com.savepointbase.model.User;
import com.savepointbase.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/steam/{steamId}")
    public ResponseEntity<User> findOrCreateBySteamId(
            @PathVariable String steamId
    ) {
        User user = userService.findOrCreateBySteamId(steamId);
        return ResponseEntity.ok(user);
    }
}
