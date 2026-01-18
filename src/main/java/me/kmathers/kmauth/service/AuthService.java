package me.kmathers.kmauth.service;

import me.kmathers.kmauth.config.KmAuthProperties;
import me.kmathers.kmauth.dto.auth.AuthenticateRequest;
import me.kmathers.kmauth.dto.auth.AuthenticateResponse;
import me.kmathers.kmauth.dto.auth.InvalidateRequest;
import me.kmathers.kmauth.dto.auth.ProfileResponse;
import me.kmathers.kmauth.dto.auth.RefreshRequest;
import me.kmathers.kmauth.dto.auth.SignoutRequest;
import me.kmathers.kmauth.dto.auth.UserResponse;
import me.kmathers.kmauth.dto.auth.ValidateRequest;
import me.kmathers.kmauth.exception.AuthException;
import me.kmathers.kmauth.model.Player;
import me.kmathers.kmauth.model.Token;
import me.kmathers.kmauth.model.User;
import me.kmathers.kmauth.repository.PlayerRepository;
import me.kmathers.kmauth.repository.TokenRepository;
import me.kmathers.kmauth.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PlayerRepository playerRepository;
    private final TokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final KmAuthProperties properties;

    public AuthService(UserRepository userRepository,
                       PlayerRepository playerRepository,
                       TokenRepository tokenRepository,
                       PasswordEncoder passwordEncoder,
                       KmAuthProperties properties) {
        this.userRepository = userRepository;
        this.playerRepository = playerRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.properties = properties;
    }

    @Transactional
    public AuthenticateResponse authenticate(AuthenticateRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .or(() -> userRepository.findByEmail(request.getUsername()))
                .orElseThrow(() -> new AuthException("Invalid credentials. Invalid username or password."));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new AuthException("Invalid credentials. Invalid username or password.");
        }

        if (!user.isEnabled()) {
            throw new AuthException("Account is disabled.");
        }

        String clientToken = request.getClientToken() != null
                ? request.getClientToken()
                : UUID.randomUUID().toString();

        Token token = createToken(user, clientToken);

        user.setLastLogin(Instant.now());
        userRepository.save(user);

        return buildAuthResponse(token, user, request.isRequestUser());
    }

    @Transactional
    public AuthenticateResponse refresh(RefreshRequest request) {
        Token existingToken = findValidToken(request.getAccessToken(), request.getClientToken());

        existingToken.setValid(false);
        tokenRepository.save(existingToken);

        String clientToken = request.getClientToken() != null
                ? request.getClientToken()
                : existingToken.getClientToken();

        Token newToken = createToken(existingToken.getUser(), clientToken);

        if (request.getSelectedProfile() != null) {
            Player player = playerRepository.findById(UUID.fromString(request.getSelectedProfile().getId()))
                    .orElseThrow(() -> new AuthException("Invalid profile."));
            newToken.setPlayer(player);
            tokenRepository.save(newToken);
        }

        return buildAuthResponse(newToken, existingToken.getUser(), request.isRequestUser());
    }

    @Transactional(readOnly = true)
    public void validate(ValidateRequest request) {
        findValidToken(request.getAccessToken(), request.getClientToken());
    }

    @Transactional
    public void invalidate(InvalidateRequest request) {
        tokenRepository.findByAccessToken(request.getAccessToken())
                .ifPresent(token -> {
                    token.setValid(false);
                    tokenRepository.save(token);
                });
    }

    @Transactional
    public void signout(SignoutRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .or(() -> userRepository.findByEmail(request.getUsername()))
                .orElseThrow(() -> new AuthException("Invalid credentials. Invalid username or password."));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new AuthException("Invalid credentials. Invalid username or password.");
        }

        tokenRepository.invalidateAllByUser(user);
    }

    private Token findValidToken(String accessToken, String clientToken) {
        Token token;
        if (clientToken != null) {
            token = tokenRepository.findByAccessTokenAndClientToken(accessToken, clientToken)
                    .orElseThrow(() -> new AuthException("Invalid token."));
        } else {
            token = tokenRepository.findByAccessToken(accessToken)
                    .orElseThrow(() -> new AuthException("Invalid token."));
        }

        if (!token.isUsable()) {
            throw new AuthException("Invalid token.");
        }

        return token;
    }

    private Token createToken(User user, String clientToken) {
        Token token = Token.builder()
                .accessToken(UUID.randomUUID().toString().replace("-", ""))
                .clientToken(clientToken)
                .user(user)
                .player(user.getSelectedPlayer())
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plus(properties.getTokenValidityHours(), ChronoUnit.HOURS))
                .valid(true)
                .build();

        return tokenRepository.save(token);
    }

    private AuthenticateResponse buildAuthResponse(Token token, User user, boolean includeUser) {
        List<ProfileResponse> availableProfiles = user.getPlayers().stream()
                .map(this::toProfileResponse)
                .collect(Collectors.toList());

        Player selectedPlayer = token.getPlayer() != null ? token.getPlayer() : user.getSelectedPlayer();

        AuthenticateResponse.Builder builder = AuthenticateResponse.builder()
                .accessToken(token.getAccessToken())
                .clientToken(token.getClientToken())
                .availableProfiles(availableProfiles);

        if (selectedPlayer != null) {
            builder.selectedProfile(toProfileResponse(selectedPlayer));
        }

        if (includeUser) {
            builder.user(UserResponse.builder()
                    .id(user.getId().toString())
                    .username(user.getUsername())
                    .build());
        }

        return builder.build();
    }

    private ProfileResponse toProfileResponse(Player player) {
        return ProfileResponse.builder()
                .id(player.getUuidNoDashes())
                .name(player.getName())
                .build();
    }

    public Token getValidToken(String accessToken) {
        Token token = tokenRepository.findByAccessToken(accessToken)
                .orElseThrow(() -> new AuthException("Invalid token."));

        if (!token.isUsable()) {
            throw new AuthException("Invalid token.");
        }

        return token;
    }
}
