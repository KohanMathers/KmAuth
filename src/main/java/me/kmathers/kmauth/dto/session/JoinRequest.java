package me.kmathers.kmauth.dto.session;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public class JoinRequest {

    @NotBlank
    @JsonProperty("accessToken")
    private String accessToken;

    @NotBlank
    @JsonProperty("selectedProfile")
    private String selectedProfile;

    @NotBlank
    @JsonProperty("serverId")
    private String serverId;

    /* ===================== */
    /* Getters / Setters     */
    /* ===================== */

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getSelectedProfile() {
        return selectedProfile;
    }

    public void setSelectedProfile(String selectedProfile) {
        this.selectedProfile = selectedProfile;
    }

    public String getServerId() {
        return serverId;
    }

    public void setServerId(String serverId) {
        this.serverId = serverId;
    }
}
