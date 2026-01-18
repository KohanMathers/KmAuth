package me.kmathers.kmauth.service;

import me.kmathers.kmauth.config.KmAuthProperties;
import me.kmathers.kmauth.dto.session.HasJoinedResponse;
import me.kmathers.kmauth.dto.session.JoinRequest;
import me.kmathers.kmauth.exception.AuthException;
import me.kmathers.kmauth.model.GameSession;
import me.kmathers.kmauth.model.Player;
import me.kmathers.kmauth.model.Token;
import me.kmathers.kmauth.repository.GameSessionRepository;
import me.kmathers.kmauth.repository.PlayerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class SessionService {

    private static final Logger log = LoggerFactory.getLogger(SessionService.class);

    private final GameSessionRepository sessionRepository;
    private final PlayerRepository playerRepository;
    private final AuthService authService;
    private final TextureService textureService;
    private final KmAuthProperties properties;

    public SessionService(GameSessionRepository sessionRepository,
                          PlayerRepository playerRepository,
                          AuthService authService,
                          TextureService textureService,
                          KmAuthProperties properties) {
        this.sessionRepository = sessionRepository;
        this.playerRepository = playerRepository;
        this.authService = authService;
        this.textureService = textureService;
        this.properties = properties;
    }

    @Transactional
    public void join(JoinRequest request, String clientIp) {
        Token token = authService.getValidToken(request.getAccessToken());

        String profileUuid = request.getSelectedProfile().replace("-", "");
        Player player = findPlayerByUuid(profileUuid);

        if (token.getPlayer() != null && !token.getPlayer().getUuid().equals(player.getUuid())) {
            throw new AuthException("Invalid token for profile.");
        }

        if (!token.getUser().getPlayers().contains(player)) {
            throw new AuthException("Profile does not belong to user.");
        }

        sessionRepository.deleteByPlayer(player);

        GameSession session = GameSession.builder()
                .serverId(request.getServerId())
                .player(player)
                .clientIp(clientIp)
                .createdAt(Instant.now())
                .expiresAt(Instant.now().plus(properties.getSessionValiditySeconds(), ChronoUnit.SECONDS))
                .verified(false)
                .build();

        sessionRepository.save(session);
        log.debug("Created game session for player {} on server {}", player.getName(), request.getServerId());
    }

    @Transactional
    public Optional<HasJoinedResponse> hasJoined(String username, String serverId, String clientIp) {
        Player player = playerRepository.findByNameIgnoreCase(username).orElse(null);

        if (player == null) {
            log.debug("Player not found: {}", username);
            return Optional.empty();
        }

        GameSession session = sessionRepository.findByServerIdAndPlayerAndVerifiedFalse(serverId, player)
                .orElse(null);

        if (session == null || session.isExpired()) {
            log.debug("No valid session found for player {} on server {}", username, serverId);
            return Optional.empty();
        }

        session.setVerified(true);
        sessionRepository.save(session);

        log.debug("Verified session for player {} on server {}", username, serverId);

        return Optional.of(buildHasJoinedResponse(player));
    }

    private HasJoinedResponse buildHasJoinedResponse(Player player) {
        List<HasJoinedResponse.PropertyResponse> properties = textureService.buildTextureProperties(player);

        return HasJoinedResponse.builder()
                .id(player.getUuidNoDashes())
                .name(player.getName())
                .properties(properties)
                .build();
    }

    private Player findPlayerByUuid(String uuid) {
        String normalizedUuid;
        if (uuid.contains("-")) {
            normalizedUuid = uuid;
        } else {
            normalizedUuid = uuid.replaceFirst(
                    "(\\p{XDigit}{8})(\\p{XDigit}{4})(\\p{XDigit}{4})(\\p{XDigit}{4})(\\p{XDigit}{12})",
                    "$1-$2-$3-$4-$5"
            );
        }

        return playerRepository.findById(UUID.fromString(normalizedUuid))
                .orElseThrow(() -> new AuthException("Invalid profile."));
    }

    @Transactional
    public void cleanupExpiredSessions() {
        sessionRepository.deleteExpiredSessions(Instant.now());
    }
}
