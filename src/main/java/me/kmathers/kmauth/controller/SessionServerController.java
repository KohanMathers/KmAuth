package me.kmathers.kmauth.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import me.kmathers.kmauth.dto.session.HasJoinedResponse;
import me.kmathers.kmauth.dto.session.JoinRequest;
import me.kmathers.kmauth.service.SessionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

/**
 * Minecraft session server endpoints.
 * Used for server join verification.
 */
@RestController
public class SessionServerController {

    private static final Logger log = LoggerFactory.getLogger(SessionServerController.class);

    private final SessionService sessionService;

    public SessionServerController(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    /**
     * Client join request - called by the Minecraft client when joining a server.
     * POST /session/minecraft/join
     */
    @PostMapping({"/sessionserver/session/minecraft/join", "/session/minecraft/join"})
    public ResponseEntity<Void> join(@Valid @RequestBody JoinRequest request,
                                     HttpServletRequest httpRequest) {
        String clientIp = getClientIp(httpRequest);
        log.debug("Join request for server {} from IP {}", request.getServerId(), clientIp);

        sessionService.join(request, clientIp);
        return ResponseEntity.noContent().build();
    }

    /**
     * Server verification request - called by the Minecraft server to verify a player.
     * GET /session/minecraft/hasJoined
     */
    @GetMapping({"/sessionserver/session/minecraft/hasJoined", "/session/minecraft/hasJoined"})
    public ResponseEntity<HasJoinedResponse> hasJoined(
            @RequestParam String username,
            @RequestParam String serverId,
            @RequestParam(required = false) String ip) {

        log.debug("HasJoined check for {} on server {}", username, serverId);

        Optional<HasJoinedResponse> response =
                sessionService.hasJoined(username, serverId, ip);

        return response
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    /**
     * Get blocked servers list (empty for custom servers).
     * GET /session/minecraft/blockedservers
     */
    @GetMapping({"/sessionserver/blockedservers", "/blockedservers"})
    public ResponseEntity<String> blockedServers() {
        return ResponseEntity.ok("");
    }

    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
