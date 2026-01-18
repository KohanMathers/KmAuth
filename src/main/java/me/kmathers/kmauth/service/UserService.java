package me.kmathers.kmauth.service;

import me.kmathers.kmauth.config.KmAuthProperties;
import me.kmathers.kmauth.exception.AuthException;
import me.kmathers.kmauth.model.Invite;
import me.kmathers.kmauth.model.Player;
import me.kmathers.kmauth.model.User;
import me.kmathers.kmauth.repository.InviteRepository;
import me.kmathers.kmauth.repository.PlayerRepository;
import me.kmathers.kmauth.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final PlayerRepository playerRepository;
    private final InviteRepository inviteRepository;
    private final PasswordEncoder passwordEncoder;
    private final KmAuthProperties properties;

    public UserService(UserRepository userRepository,
                       PlayerRepository playerRepository,
                       InviteRepository inviteRepository,
                       PasswordEncoder passwordEncoder,
                       KmAuthProperties properties) {
        this.userRepository = userRepository;
        this.playerRepository = playerRepository;
        this.inviteRepository = inviteRepository;
        this.passwordEncoder = passwordEncoder;
        this.properties = properties;
    }

    @Transactional
    public User registerUser(String username,
                             String password,
                             String email,
                             String playerName,
                             String inviteCode) {

        if (properties.isRequireInvite()) {
            if (inviteCode == null || inviteCode.isBlank()) {
                throw new AuthException("Invite code required for registration.");
            }

            Invite invite = inviteRepository.findByCode(inviteCode)
                    .orElseThrow(() -> new AuthException("Invalid invite code."));

            if (!invite.isUsable()) {
                throw new AuthException("Invite code has expired or reached maximum uses.");
            }

            invite.incrementUseCount();
            inviteRepository.save(invite);
        }

        if (userRepository.existsByUsername(username)) {
            throw new AuthException("Username already taken.");
        }

        if (email != null && userRepository.existsByEmail(email)) {
            throw new AuthException("Email already registered.");
        }

        String actualPlayerName = playerName != null ? playerName : username;
        if (playerRepository.existsByNameIgnoreCase(actualPlayerName)) {
            throw new AuthException("Player name already taken.");
        }

        User user = User.builder()
                .username(username)
                .passwordHash(passwordEncoder.encode(password))
                .email(email)
                .build();

        user = userRepository.save(user);

        Player player = Player.builder()
                .uuid(UUID.randomUUID())
                .name(actualPlayerName)
                .user(user)
                .selected(true)
                .build();

        playerRepository.save(player);

        log.info("Registered new user: {} with player: {}", username, actualPlayerName);

        return user;
    }

    @Transactional
    public Player addPlayer(User user, String playerName) {
        if (playerRepository.existsByNameIgnoreCase(playerName)) {
            throw new AuthException("Player name already taken.");
        }

        // Deselect current selected player
        user.getPlayers().forEach(p -> {
            if (p.isSelected()) {
                p.setSelected(false);
                playerRepository.save(p);
            }
        });

        Player player = Player.builder()
                .uuid(UUID.randomUUID())
                .name(playerName)
                .user(user)
                .selected(true)
                .build();

        return playerRepository.save(player);
    }

    @Transactional
    public void selectPlayer(User user, UUID playerUuid) {
        Player targetPlayer = playerRepository.findById(playerUuid)
                .orElseThrow(() -> new AuthException("Player not found."));

        if (!targetPlayer.getUser().getId().equals(user.getId())) {
            throw new AuthException("Player does not belong to user.");
        }

        user.getPlayers().forEach(p -> {
            boolean shouldBeSelected = p.getUuid().equals(playerUuid);
            if (p.isSelected() != shouldBeSelected) {
                p.setSelected(shouldBeSelected);
                playerRepository.save(p);
            }
        });
    }

    @Transactional
    public Invite createInvite(User creator, int maxUses) {
        String code = generateInviteCode();
        while (inviteRepository.existsByCode(code)) {
            code = generateInviteCode();
        }

        Invite invite = Invite.builder()
                .code(code)
                .createdBy(creator)
                .maxUses(maxUses)
                .build();

        return inviteRepository.save(invite);
    }

    private String generateInviteCode() {
        return UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase();
    }
}
