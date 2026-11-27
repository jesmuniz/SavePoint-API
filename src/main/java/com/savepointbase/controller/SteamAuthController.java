
package com.savepointbase.controller;

import com.savepointbase.config.SteamAuthConfig;
import com.savepointbase.model.User;
import com.savepointbase.service.SteamOpenIdService;
import com.savepointbase.service.SteamOpenIdValidator;
import com.savepointbase.service.SteamNonceValidator;
import com.savepointbase.service.SteamStateService;
import com.savepointbase.service.UserService;
import com.savepointbase.dto.AuthResponseDTO;
import com.savepointbase.service.JwtService;
import com.savepointbase.service.AuthCodeService;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/steam/auth")
public class SteamAuthController {

    private final SteamAuthConfig steamAuthConfig;
    private final SteamOpenIdService steamOpenIdService;
    private final SteamOpenIdValidator steamOpenIdValidator;
    private final SteamNonceValidator steamNonceValidator;
    private final SteamStateService steamStateService;
    private final UserService userService;
    private final JwtService jwtService;
    private final AuthCodeService authCodeService;

    @Value("${jwt.expiration}")
    private long jwtExpiration;

    public SteamAuthController(
            SteamAuthConfig steamAuthConfig,
            SteamOpenIdService steamOpenIdService,
            SteamOpenIdValidator steamOpenIdValidator,
            SteamNonceValidator steamNonceValidator,
            SteamStateService steamStateService,
            UserService userService,
            JwtService jwtService,
            AuthCodeService authCodeService
    ) {
        this.steamAuthConfig = steamAuthConfig;
        this.steamOpenIdService = steamOpenIdService;
        this.steamOpenIdValidator = steamOpenIdValidator;
        this.steamNonceValidator = steamNonceValidator;
        this.steamStateService = steamStateService;
        this.userService = userService;
        this.jwtService = jwtService;
        this.authCodeService = authCodeService;
    }

    @GetMapping("/login")
    public ResponseEntity<Void> login(HttpSession session) {

        String state = steamStateService.generateState(session);

        String returnToWithState = steamAuthConfig.getReturnUrl()
                + "?state="
                + URLEncoder.encode(state, StandardCharsets.UTF_8);

        String returnTo = URLEncoder.encode(
                returnToWithState,
                StandardCharsets.UTF_8
        );

        String realm = URLEncoder.encode(
                steamAuthConfig.getRealm(),
                StandardCharsets.UTF_8
        );

        String steamUrl = SteamAuthConfig.OPENID_URL
                + "?openid.ns=http://specs.openid.net/auth/2.0"
                + "&openid.mode=checkid_setup"
                + "&openid.return_to=" + returnTo
                + "&openid.realm=" + realm
                + "&openid.identity=http://specs.openid.net/auth/2.0/identifier_select"
                + "&openid.claimed_id=http://specs.openid.net/auth/2.0/identifier_select";

        HttpHeaders headers = new HttpHeaders();
        headers.setLocation(URI.create(steamUrl));

        return new ResponseEntity<>(headers, HttpStatus.FOUND);
    }

    @GetMapping("/callback")
    public ResponseEntity<Void> callback(
            @RequestParam MultiValueMap<String, String> params,
            @RequestParam String state,
            HttpSession session
    ) {

        boolean validState =
                steamStateService.validateAndConsumeState(session, state);

        if (!validState) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "State inválido, expirado ou já utilizado."
            );
        }

        String expectedReturnTo = steamAuthConfig.getReturnUrl()
                + "?state="
                + URLEncoder.encode(state, StandardCharsets.UTF_8);

        boolean validStructure =
                steamOpenIdValidator.validate(params, expectedReturnTo);

        if (!validStructure) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Resposta OpenID inválida."
            );
        }

        boolean authenticated =
                steamOpenIdService.validateResponse(params);

        if (!authenticated) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Falha na autenticação com a Steam."
            );
        }

        String nonce = params.getFirst("openid.response_nonce");

        if (!steamNonceValidator.validate(nonce)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Nonce inválido, expirado ou já utilizado."
            );
        }

        String claimedId = params.getFirst("openid.claimed_id");

        String steamId = claimedId.substring(
                claimedId.lastIndexOf("/") + 1
        );

        User user = userService.findOrCreateBySteamId(steamId);

        String code = authCodeService.generateCode(user.getId());

        String redirectUrl =
                "br.unasp.savepoint://auth/callback?code=" + code;

        HttpHeaders headers = new HttpHeaders();
        headers.setLocation(URI.create(redirectUrl));

        return new ResponseEntity<>(headers, HttpStatus.FOUND);
    }
}
