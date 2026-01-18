package me.kmathers.kmauth.controller;

import me.kmathers.kmauth.config.KmAuthProperties;
import me.kmathers.kmauth.dto.auth.AuthenticateResponse;
import me.kmathers.kmauth.dto.auth.ProfileResponse;
import me.kmathers.kmauth.dto.microsoft.MinecraftAuthResponse;
import me.kmathers.kmauth.dto.microsoft.MinecraftProfileResponse;
import me.kmathers.kmauth.dto.microsoft.XboxAuthResponse;
import me.kmathers.kmauth.exception.AuthException;
import me.kmathers.kmauth.model.Player;
import me.kmathers.kmauth.model.Token;
import me.kmathers.kmauth.model.User;
import me.kmathers.kmauth.repository.PlayerRepository;
import me.kmathers.kmauth.repository.TokenRepository;
import me.kmathers.kmauth.repository.UserRepository;
import me.kmathers.kmauth.service.MicrosoftAuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Microsoft OAuth integration endpoints.
 * Allows users to link their Microsoft accounts and import their Minecraft profiles.
 */
@Controller
@RequestMapping("/oauth/microsoft")
public class MicrosoftOAuthController {

    private static final Logger log = LoggerFactory.getLogger(MicrosoftOAuthController.class);

    private final MicrosoftAuthService microsoftAuthService;
    private final UserRepository userRepository;
    private final PlayerRepository playerRepository;
    private final TokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final KmAuthProperties properties;

    public MicrosoftOAuthController(MicrosoftAuthService microsoftAuthService,
                                    UserRepository userRepository,
                                    PlayerRepository playerRepository,
                                    TokenRepository tokenRepository,
                                    PasswordEncoder passwordEncoder,
                                    KmAuthProperties properties) {
        this.microsoftAuthService = microsoftAuthService;
        this.userRepository = userRepository;
        this.playerRepository = playerRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.properties = properties;
    }

    /**
     * Redirect to Microsoft OAuth login.
     */
    @GetMapping("/login")
    public String login() {
        if (!properties.isAllowMicrosoftAuth()) {
            throw new AuthException("Microsoft authentication is disabled.");
        }

        String authUrl = microsoftAuthService.buildAuthorizationUrl();
        return "redirect:" + authUrl;
    }

    /**
     * OAuth callback - handles the authorization code from Microsoft.
     */
    @GetMapping("/callback")
    public String callback(@RequestParam(required = false) String code,
                           @RequestParam(required = false) String error,
                           Model model) {

        if (error != null) {
            model.addAttribute("error", "Microsoft authentication failed: " + error);
            return "oauth-error";
        }

        if (code == null) {
            model.addAttribute("error", "No authorization code received.");
            return "oauth-error";
        }

        try {
            // Exchange code for Microsoft access token
            String msAccessToken = microsoftAuthService.exchangeCodeForToken(code).block();

            // Authenticate with Xbox Live
            XboxAuthResponse xblResponse = microsoftAuthService.authenticateWithXbox(msAccessToken).block();
            if (xblResponse == null) {
                throw new AuthException("Failed to authenticate with Xbox Live");
            }

            // Get XSTS token
            XboxAuthResponse xstsResponse = microsoftAuthService.authenticateWithXsts(xblResponse.getToken()).block();
            if (xstsResponse == null) {
                throw new AuthException("Failed to get XSTS token");
            }

            // Authenticate with Minecraft services
            String userHash = xblResponse.getUserHash();
            MinecraftAuthResponse mcAuth = microsoftAuthService.authenticateWithMinecraft(
                    xstsResponse.getToken(), userHash).block();
            if (mcAuth == null) {
                throw new AuthException("Failed to authenticate with Minecraft services");
            }

            // Get Minecraft profile
            MinecraftProfileResponse mcProfile = microsoftAuthService.getMinecraftProfile(mcAuth.getAccessToken()).block();
            if (mcProfile == null) {
                throw new AuthException("Failed to get Minecraft profile - do you own the game?");
            }

            // Find or create user
            User user = findOrCreateUser(mcProfile, mcAuth);

            // Create auth token
            Token token = createToken(user);

            model.addAttribute("accessToken", token.getAccessToken());
            model.addAttribute("clientToken", token.getClientToken());
            model.addAttribute("username", user.getUsername());
            model.addAttribute("playerName",
                    user.getSelectedPlayer() != null ? user.getSelectedPlayer().getName() : "Unknown");

            return "oauth-success";

        } catch (Exception e) {
            log.error("Microsoft OAuth error", e);
            model.addAttribute("error", e.getMessage());
            return "oauth-error";
        }
    }

    /**
     * API endpoint for Microsoft authentication (for launcher integration).
     */
    @PostMapping("/authenticate")
    @ResponseBody
    public ResponseEntity<AuthenticateResponse> authenticateApi(@RequestParam String code,
                                                               @RequestParam(required = false) String clientToken) {
        if (!properties.isAllowMicrosoftAuth()) {
            throw new AuthException("Microsoft authentication is disabled.");
        }

        try {
            String msAccessToken = microsoftAuthService.exchangeCodeForToken(code).block();

            XboxAuthResponse xblResponse = microsoftAuthService.authenticateWithXbox(msAccessToken).block();
            XboxAuthResponse xstsResponse = microsoftAuthService.authenticateWithXsts(xblResponse.getToken()).block();

            String userHash = xblResponse.getUserHash();
            MinecraftAuthResponse mcAuth = microsoftAuthService.authenticateWithMinecraft(
                    xstsResponse.getToken(), userHash).block();

            MinecraftProfileResponse mcProfile = microsoftAuthService.getMinecraftProfile(mcAuth.getAccessToken()).block();
            if (mcProfile == null) {
                throw new AuthException("No Minecraft profile found.");
            }

            User user = findOrCreateUser(mcProfile, mcAuth);
            Token token = createToken(user, clientToken);

            return ResponseEntity.ok(buildAuthResponse(token, user));

        } catch (Exception e) {
            log.error("Microsoft API authentication error", e);
            throw new AuthException("Microsoft authentication failed: " + e.getMessage());
        }
    }

    private User findOrCreateUser(MinecraftProfileResponse mcProfile, MinecraftAuthResponse mcAuth) {
        String microsoftId = mcProfile.getId();

        User user = userRepository.findByMicrosoftId(microsoftId).orElse(null);

        if (user == null) {
            // Create new user
            user = User.builder()
                    .username(mcProfile.getName())
                    .passwordHash(passwordEncoder.encode(UUID.randomUUID().toString()))
                    .microsoftId(microsoftId)
                    .xboxGamertag(mcAuth.getUsername())
                    .build();

            user = userRepository.save(user);

            // Create player from Microsoft profile
            Player player = Player.builder()
                    .uuid(UUID.fromString(normalizeUuid(mcProfile.getId())))
                    .name(mcProfile.getName())
                    .user(user)
                    .selected(true)
                    .build();

            MinecraftProfileResponse.Skin activeSkin = mcProfile.getActiveSkin();
            if (activeSkin != null) {
                player.setSkinUrl(activeSkin.getUrl());
                player.setSkinVariant("slim".equalsIgnoreCase(activeSkin.getVariant())
                        ? Player.SkinVariant.SLIM
                        : Player.SkinVariant.CLASSIC);
            }

            MinecraftProfileResponse.Cape activeCape = mcProfile.getActiveCape();
            if (activeCape != null) {
                player.setCapeUrl(activeCape.getUrl());
            }

            playerRepository.save(player);

            log.info("Created new user from Microsoft account: {}", mcProfile.getName());
        } else {
            // Update existing user
            user.setXboxGamertag(mcAuth.getUsername());
            user.setLastLogin(Instant.now());
            userRepository.save(user);
        }

        return user;
    }

    private Token createToken(User user) {
        return createToken(user, UUID.randomUUID().toString());
    }

    private Token createToken(User user, String clientToken) {
        Token token = Token.builder()
                .accessToken(UUID.randomUUID().toString().replace("-", ""))
                .clientToken(clientToken != null ? clientToken : UUID.randomUUID().toString())
                .user(user)
                .player(user.getSelectedPlayer())
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plus(properties.getTokenValidityHours(), ChronoUnit.HOURS))
                .valid(true)
                .build();

        return tokenRepository.save(token);
    }

    private AuthenticateResponse buildAuthResponse(Token token, User user) {
        List<ProfileResponse> availableProfiles = user.getPlayers().stream()
                .map(p -> ProfileResponse.builder()
                        .id(p.getUuidNoDashes())
                        .name(p.getName())
                        .build())
                .collect(Collectors.toList());

        Player selectedPlayer = token.getPlayer() != null ? token.getPlayer() : user.getSelectedPlayer();

        AuthenticateResponse.Builder builder = AuthenticateResponse.builder()
                .accessToken(token.getAccessToken())
                .clientToken(token.getClientToken())
                .availableProfiles(availableProfiles);

        if (selectedPlayer != null) {
            builder.selectedProfile(ProfileResponse.builder()
                    .id(selectedPlayer.getUuidNoDashes())
                    .name(selectedPlayer.getName())
                    .build());
        }

        return builder.build();
    }

    private String normalizeUuid(String uuid) {
        if (uuid.contains("-")) {
            return uuid;
        }
        return uuid.replaceFirst(
                "(\\p{XDigit}{8})(\\p{XDigit}{4})(\\p{XDigit}{4})(\\p{XDigit}{4})(\\p{XDigit}{12})",
                "$1-$2-$3-$4-$5"
        );
    }
}
