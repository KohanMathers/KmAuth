package me.kmathers.kmauth.controller;

import me.kmathers.kmauth.dto.auth.ProfileResponse;
import me.kmathers.kmauth.dto.session.HasJoinedResponse;
import me.kmathers.kmauth.service.ProfileService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Profile lookup endpoints.
 * Used for player name/UUID resolution.
 */
@RestController
public class ProfileController {

    private static final Logger log = LoggerFactory.getLogger(ProfileController.class);

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    /**
     * Get profile by player name.
     * GET /users/profiles/minecraft/:playerName
     */
    @GetMapping({"/users/profiles/minecraft/{playerName}", "/api/profiles/minecraft/{playerName}"})
    public ResponseEntity<ProfileResponse> getProfileByName(@PathVariable String playerName) {
        log.debug("Profile lookup for name: {}", playerName);

        return profileService.getProfileByName(playerName)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    /**
     * Get profile by UUID with textures.
     * GET /session/minecraft/profile/:uuid
     */
    @GetMapping({"/sessionserver/session/minecraft/profile/{uuid}", "/session/minecraft/profile/{uuid}"})
    public ResponseEntity<HasJoinedResponse> getProfileByUuid(
            @PathVariable String uuid,
            @RequestParam(defaultValue = "true") boolean unsigned) {

        log.debug("Profile lookup for UUID: {}", uuid);

        return profileService.getProfileByUuid(uuid, true)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    /**
     * Bulk profile lookup by names.
     * POST /profiles/minecraft
     */
    @PostMapping({"/profiles/minecraft", "/api/profiles/minecraft"})
    public ResponseEntity<List<ProfileResponse>> lookupProfiles(@RequestBody List<String> names) {
        log.debug("Bulk profile lookup for {} names", names.size());

        if (names.size() > 10) {
            names = names.subList(0, 10);
        }

        List<ProfileResponse> profiles = profileService.lookupProfiles(names);
        return ResponseEntity.ok(profiles);
    }

    /**
     * Alternative bulk lookup endpoint.
     * POST /minecraft/profile/lookup/bulk/byname
     */
    @PostMapping("/minecraft/profile/lookup/bulk/byname")
    public ResponseEntity<List<ProfileResponse>> bulkLookupByName(@RequestBody List<String> names) {
        return lookupProfiles(names);
    }
}
