package me.kmathers.kmauth.service;

import me.kmathers.kmauth.config.KmAuthProperties;
import me.kmathers.kmauth.dto.microsoft.MinecraftAuthRequest;
import me.kmathers.kmauth.dto.microsoft.MinecraftAuthResponse;
import me.kmathers.kmauth.dto.microsoft.MinecraftProfileResponse;
import me.kmathers.kmauth.dto.microsoft.XboxAuthRequest;
import me.kmathers.kmauth.dto.microsoft.XboxAuthResponse;
import me.kmathers.kmauth.exception.AuthException;
import me.kmathers.kmauth.model.Player;
import me.kmathers.kmauth.model.User;
import me.kmathers.kmauth.repository.PlayerRepository;
import me.kmathers.kmauth.repository.UserRepository;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class MicrosoftAuthService {
    private static final String XBOX_AUTH_URL = "https://user.auth.xboxlive.com/user/authenticate";
    private static final String XSTS_AUTH_URL = "https://xsts.auth.xboxlive.com/xsts/authorize";
    private static final String MC_AUTH_URL = "https://api.minecraftservices.com/authentication/login_with_xbox";
    private static final String MC_PROFILE_URL = "https://api.minecraftservices.com/minecraft/profile";

    private final WebClient webClient;
    private final UserRepository userRepository;
    private final PlayerRepository playerRepository;
    private final PasswordEncoder passwordEncoder;
    private final KmAuthProperties properties;

    public MicrosoftAuthService(WebClient webClient,
                                UserRepository userRepository,
                                PlayerRepository playerRepository,
                                PasswordEncoder passwordEncoder,
                                KmAuthProperties properties) {
        this.webClient = webClient;
        this.userRepository = userRepository;
        this.playerRepository = playerRepository;
        this.passwordEncoder = passwordEncoder;
        this.properties = properties;
    }

    public String buildAuthorizationUrl() {
        String clientId = properties.getMicrosoft().getClientId();
        String redirectUri = properties.getMicrosoft().getRedirectUri();

        return "https://login.live.com/oauth20_authorize.srf" +
                "?client_id=" + clientId +
                "&response_type=code" +
                "&redirect_uri=" + redirectUri +
                "&scope=XboxLive.signin%20offline_access" +
                "&state=" + UUID.randomUUID().toString();
    }

    public Mono<String> exchangeCodeForToken(String code) {
        String clientId = properties.getMicrosoft().getClientId();
        String clientSecret = properties.getMicrosoft().getClientSecret();
        String redirectUri = properties.getMicrosoft().getRedirectUri();

        return webClient.post()
                .uri("https://login.live.com/oauth20_token.srf")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(BodyInserters.fromFormData("client_id", clientId)
                        .with("client_secret", clientSecret)
                        .with("code", code)
                        .with("grant_type", "authorization_code")
                        .with("redirect_uri", redirectUri))
                .retrieve()
                .bodyToMono(Map.class)
                .map(response -> (String) response.get("access_token"));
    }

    public Mono<XboxAuthResponse> authenticateWithXbox(String msAccessToken) {
        Map<String, Object> requestProperties = new LinkedHashMap<>();
        requestProperties.put("AuthMethod", "RPS");
        requestProperties.put("SiteName", "user.auth.xboxlive.com");
        requestProperties.put("RpsTicket", "d=" + msAccessToken);

        XboxAuthRequest request = XboxAuthRequest.builder()
                .properties(requestProperties)
                .relyingParty("http://auth.xboxlive.com")
                .tokenType("JWT")
                .build();

        return webClient.post()
                .uri(XBOX_AUTH_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(XboxAuthResponse.class);
    }

    public Mono<XboxAuthResponse> authenticateWithXsts(String xblToken) {
        Map<String, Object> requestProperties = new LinkedHashMap<>();
        requestProperties.put("SandboxId", "RETAIL");
        requestProperties.put("UserTokens", List.of(xblToken));

        XboxAuthRequest request = XboxAuthRequest.builder()
                .properties(requestProperties)
                .relyingParty("rp://api.minecraftservices.com/")
                .tokenType("JWT")
                .build();

        return webClient.post()
                .uri(XSTS_AUTH_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(XboxAuthResponse.class);
    }

    public Mono<MinecraftAuthResponse> authenticateWithMinecraft(String xstsToken, String userHash) {
        String identityToken = "XBL3.0 x=" + userHash + ";" + xstsToken;

        MinecraftAuthRequest request = MinecraftAuthRequest.builder()
                .identityToken(identityToken)
                .build();

        return webClient.post()
                .uri(MC_AUTH_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(MinecraftAuthResponse.class);
    }

    public Mono<MinecraftProfileResponse> getMinecraftProfile(String mcAccessToken) {
        return webClient.get()
                .uri(MC_PROFILE_URL)
                .header("Authorization", "Bearer " + mcAccessToken)
                .retrieve()
                .bodyToMono(MinecraftProfileResponse.class);
    }

    @Transactional
    public User linkMicrosoftAccount(String msAccessToken, String localUsername, String localPassword) {
        // This method links a Microsoft account to a local account
        // or creates a new account if one doesn't exist

        XboxAuthResponse xblResponse = authenticateWithXbox(msAccessToken).block();
        if (xblResponse == null) {
            throw new AuthException("Failed to authenticate with Xbox Live");
        }

        XboxAuthResponse xstsResponse = authenticateWithXsts(xblResponse.getToken()).block();
        if (xstsResponse == null) {
            throw new AuthException("Failed to get XSTS token");
        }

        String userHash = xblResponse.getUserHash();
        MinecraftAuthResponse mcAuth = authenticateWithMinecraft(xstsResponse.getToken(), userHash).block();
        if (mcAuth == null) {
            throw new AuthException("Failed to authenticate with Minecraft services");
        }

        MinecraftProfileResponse mcProfile = getMinecraftProfile(mcAuth.getAccessToken()).block();
        if (mcProfile == null) {
            throw new AuthException("Failed to get Minecraft profile - do you own the game?");
        }

        // Check if user already exists with this Microsoft account
        User existingUser = userRepository.findByMicrosoftId(mcProfile.getId()).orElse(null);
        if (existingUser != null) {
            return existingUser;
        }

        // Create new user with Microsoft link
        User user = User.builder()
                .username(localUsername != null ? localUsername : mcProfile.getName())
                .passwordHash(localPassword != null
                        ? passwordEncoder.encode(localPassword)
                        : passwordEncoder.encode(UUID.randomUUID().toString()))
                .microsoftId(mcProfile.getId())
                .xboxGamertag(mcAuth.getUsername())
                .build();

        user = userRepository.save(user);

        // Create player profile from Microsoft account
        Player player = Player.builder()
                .uuid(UUID.fromString(normalizeUuid(mcProfile.getId())))
                .name(mcProfile.getName())
                .user(user)
                .selected(true)
                .build();

        // Set skin from Microsoft profile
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

        return user;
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
