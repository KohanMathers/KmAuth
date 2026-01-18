package me.kmathers.kmauth.service;

import me.kmathers.kmauth.dto.auth.ProfileResponse;
import me.kmathers.kmauth.dto.session.HasJoinedResponse;
import me.kmathers.kmauth.model.Player;
import me.kmathers.kmauth.repository.PlayerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ProfileService {
    private final PlayerRepository playerRepository;
    private final TextureService textureService;

    public ProfileService(PlayerRepository playerRepository,
                          TextureService textureService) {
        this.playerRepository = playerRepository;
        this.textureService = textureService;
    }

    @Transactional(readOnly = true)
    public Optional<ProfileResponse> getProfileByName(String playerName) {
        return playerRepository.findByNameIgnoreCase(playerName)
                .map(this::toProfileResponse);
    }

    @Transactional(readOnly = true)
    public Optional<HasJoinedResponse> getProfileByUuid(String uuid, boolean includeTextures) {
        String normalizedUuid = normalizeUuid(uuid);

        return playerRepository.findById(UUID.fromString(normalizedUuid))
                .map(player -> toDetailedProfile(player, includeTextures));
    }

    @Transactional(readOnly = true)
    public List<ProfileResponse> lookupProfiles(List<String> names) {
        List<String> lowerNames = names.stream()
                .map(String::toLowerCase)
                .collect(Collectors.toList());

        return playerRepository.findByNameInIgnoreCase(lowerNames).stream()
                .map(this::toProfileResponse)
                .collect(Collectors.toList());
    }

    private ProfileResponse toProfileResponse(Player player) {
        return ProfileResponse.builder()
                .id(player.getUuidNoDashes())
                .name(player.getName())
                .build();
    }

    private HasJoinedResponse toDetailedProfile(Player player, boolean includeTextures) {
        HasJoinedResponse.Builder builder = HasJoinedResponse.builder()
                .id(player.getUuidNoDashes())
                .name(player.getName());

        if (includeTextures) {
            builder.properties(textureService.buildTextureProperties(player));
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
