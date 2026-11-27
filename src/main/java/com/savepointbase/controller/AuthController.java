
package com.savepointbase.controller;

import com.savepointbase.dto.AuthCodeRequestDTO;
import com.savepointbase.dto.AuthResponseDTO;
import com.savepointbase.model.User;
import com.savepointbase.service.AuthCodeService;
import com.savepointbase.service.JwtService;
import com.savepointbase.service.UserService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;

import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthCodeService authCodeService;
    private final JwtService jwtService;
    private final UserService userService;

    @Value("${jwt.expiration}")
    private long jwtExpiration;

    public AuthController(
            AuthCodeService authCodeService,
            JwtService jwtService,
            UserService userService
    ) {
        this.authCodeService = authCodeService;
        this.jwtService = jwtService;
        this.userService = userService;
    }

    @PostMapping("/exchange")
    public ResponseEntity<AuthResponseDTO> exchangeCode(
            @Valid @RequestBody AuthCodeRequestDTO request
    ) {

        UUID userId = authCodeService.consumeCode(request.code())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Código inválido, expirado ou já utilizado."
                ));

        User user = userService.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Usuário não encontrado."
                ));

        String accessToken = jwtService.generateToken(user.getId());

        AuthResponseDTO response = new AuthResponseDTO(
                user.getId(),
                user.getSteamId(),
                accessToken,
                "Bearer",
                jwtExpiration
        );

        return ResponseEntity.ok(response);
    }
}
