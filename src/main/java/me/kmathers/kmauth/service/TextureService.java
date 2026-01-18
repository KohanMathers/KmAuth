package me.kmathers.kmauth.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import me.kmathers.kmauth.config.KmAuthProperties;
import me.kmathers.kmauth.dto.profile.TexturesProperty;
import me.kmathers.kmauth.dto.session.HasJoinedResponse;
import me.kmathers.kmauth.model.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class TextureService {

    private static final Logger log = LoggerFactory.getLogger(TextureService.class);

    private final KmAuthProperties properties;
    private final ObjectMapper objectMapper;

    public TextureService(KmAuthProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    public List<HasJoinedResponse.PropertyResponse> buildTextureProperties(Player player) {
        List<HasJoinedResponse.PropertyResponse> props = new ArrayList<>();

        TexturesProperty texturesProperty = buildTexturesProperty(player);
        String texturesJson;
        try {
            texturesJson = objectMapper.writeValueAsString(texturesProperty);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize textures property", e);
            return props;
        }

        String texturesBase64 = Base64.getEncoder()
                .encodeToString(texturesJson.getBytes(StandardCharsets.UTF_8));

        HasJoinedResponse.PropertyResponse.Builder propBuilder =
                HasJoinedResponse.PropertyResponse.builder()
                        .name("textures")
                        .value(texturesBase64);

        if (player.getSkinSignature() != null) {
            propBuilder.signature(player.getSkinSignature());
        }

        props.add(propBuilder.build());
        return props;
    }

    private TexturesProperty buildTexturesProperty(Player player) {
        Map<String, TexturesProperty.TextureData> textures = new LinkedHashMap<>();

        String skinUrl = player.getSkinUrl();
        if (skinUrl == null && properties.getDefaultSkinUrl() != null) {
            skinUrl = properties.getDefaultSkinUrl();
        }

        if (skinUrl != null) {
            TexturesProperty.TextureData.Builder skinBuilder =
                    TexturesProperty.TextureData.builder()
                            .url(skinUrl);

            if (player.getSkinVariant() == Player.SkinVariant.SLIM) {
                skinBuilder.metadata(Map.of("model", "slim"));
            }

            textures.put("SKIN", skinBuilder.build());
        }

        String capeUrl = player.getCapeUrl();
        if (capeUrl == null && properties.getDefaultCapeUrl() != null) {
            capeUrl = properties.getDefaultCapeUrl();
        }

        if (capeUrl != null) {
            textures.put("CAPE",
                    TexturesProperty.TextureData.builder()
                            .url(capeUrl)
                            .build());
        }

        return TexturesProperty.builder()
                .timestamp(System.currentTimeMillis())
                .profileId(player.getUuidNoDashes())
                .profileName(player.getName())
                .textures(textures)
                .build();
    }

    public String getTexturesPropertyBase64(Player player) {
        TexturesProperty texturesProperty = buildTexturesProperty(player);
        try {
            String json = objectMapper.writeValueAsString(texturesProperty);
            return Base64.getEncoder()
                    .encodeToString(json.getBytes(StandardCharsets.UTF_8));
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize textures property", e);
            return "";
        }
    }
}
