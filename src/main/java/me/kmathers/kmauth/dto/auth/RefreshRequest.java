package me.kmathers.kmauth.dto.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public class RefreshRequest {

    @NotBlank
    @JsonProperty("accessToken")
    private String accessToken;

    @JsonProperty("clientToken")
    private String clientToken;

    @JsonProperty("requestUser")
    private boolean requestUser = false;

    @JsonProperty("selectedProfile")
    private ProfileResponse selectedProfile;

    /* ===================== */
    /* Getters / Setters     */
    /* ===================== */

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getClientToken() {
        return clientToken;
    }

    public void setClientToken(String clientToken) {
        this.clientToken = clientToken;
    }

    public boolean isRequestUser() {
        return requestUser;
    }

    public void setRequestUser(boolean requestUser) {
        this.requestUser = requestUser;
    }

    public ProfileResponse getSelectedProfile() {
        return selectedProfile;
    }

    public void setSelectedProfile(ProfileResponse selectedProfile) {
        this.selectedProfile = selectedProfile;
    }
}
