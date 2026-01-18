package me.kmathers.kmauth.controller;

import jakarta.validation.Valid;
import me.kmathers.kmauth.dto.auth.AuthenticateRequest;
import me.kmathers.kmauth.dto.auth.AuthenticateResponse;
import me.kmathers.kmauth.dto.auth.InvalidateRequest;
import me.kmathers.kmauth.dto.auth.RefreshRequest;
import me.kmathers.kmauth.dto.auth.SignoutRequest;
import me.kmathers.kmauth.dto.auth.ValidateRequest;
import me.kmathers.kmauth.service.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Yggdrasil authentication endpoints.
 * These are the standard Minecraft auth server endpoints.
 */
@RestController
public class AuthServerController {

    private static final Logger log = LoggerFactory.getLogger(AuthServerController.class);

    private final AuthService authService;

    public AuthServerController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Authenticate with username and password.
     * POST /authserver/authenticate
     */
    @PostMapping({"/authserver/authenticate", "/auth/authenticate"})
    public ResponseEntity<AuthenticateResponse> authenticate(@Valid @RequestBody AuthenticateRequest request) {
        log.debug("Authenticate request for user: {}", request.getUsername());
        AuthenticateResponse response = authService.authenticate(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Refresh an access token.
     * POST /authserver/refresh
     */
    @PostMapping({"/authserver/refresh", "/auth/refresh"})
    public ResponseEntity<AuthenticateResponse> refresh(@Valid @RequestBody RefreshRequest request) {
        log.debug("Refresh token request");
        AuthenticateResponse response = authService.refresh(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Validate an access token.
     * POST /authserver/validate
     */
    @PostMapping({"/authserver/validate", "/auth/validate"})
    public ResponseEntity<Void> validate(@Valid @RequestBody ValidateRequest request) {
        log.debug("Validate token request");
        authService.validate(request);
        return ResponseEntity.noContent().build();
    }

    /**
     * Invalidate an access token.
     * POST /authserver/invalidate
     */
    @PostMapping({"/authserver/invalidate", "/auth/invalidate"})
    public ResponseEntity<Void> invalidate(@Valid @RequestBody InvalidateRequest request) {
        log.debug("Invalidate token request");
        authService.invalidate(request);
        return ResponseEntity.noContent().build();
    }

    /**
     * Sign out (invalidate all tokens for a user).
     * POST /authserver/signout
     */
    @PostMapping({"/authserver/signout", "/auth/signout"})
    public ResponseEntity<Void> signout(@Valid @RequestBody SignoutRequest request) {
        log.debug("Signout request for user: {}", request.getUsername());
        authService.signout(request);
        return ResponseEntity.noContent().build();
    }
}
