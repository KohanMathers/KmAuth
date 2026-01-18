package me.kmathers.kmauth.dto.auth;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuthenticateResponse {

    @JsonProperty("accessToken")
    private String accessToken;

    @JsonProperty("clientToken")
    private String clientToken;

    @JsonProperty("availableProfiles")
    private List<ProfileResponse> availableProfiles;

    @JsonProperty("selectedProfile")
    private ProfileResponse selectedProfile;

    private UserResponse user;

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

    public List<ProfileResponse> getAvailableProfiles() {
        return availableProfiles;
    }

    public void setAvailableProfiles(List<ProfileResponse> availableProfiles) {
        this.availableProfiles = availableProfiles;
    }

    public ProfileResponse getSelectedProfile() {
        return selectedProfile;
    }

    public void setSelectedProfile(ProfileResponse selectedProfile) {
        this.selectedProfile = selectedProfile;
    }

    public UserResponse getUser() {
        return user;
    }

    public void setUser(UserResponse user) {
        this.user = user;
    }

    /* ===================== */
    /* Builder               */
    /* ===================== */

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {

        private String accessToken;
        private String clientToken;
        private List<ProfileResponse> availableProfiles;
        private ProfileResponse selectedProfile;
        private UserResponse user;

        public Builder accessToken(String accessToken) {
            this.accessToken = accessToken;
            return this;
        }

        public Builder clientToken(String clientToken) {
            this.clientToken = clientToken;
            return this;
        }

        public Builder availableProfiles(List<ProfileResponse> availableProfiles) {
            this.availableProfiles = availableProfiles;
            return this;
        }

        public Builder selectedProfile(ProfileResponse selectedProfile) {
            this.selectedProfile = selectedProfile;
            return this;
        }

        public Builder user(UserResponse user) {
            this.user = user;
            return this;
        }

        public AuthenticateResponse build() {
            AuthenticateResponse response = new AuthenticateResponse();
            response.accessToken = this.accessToken;
            response.clientToken = this.clientToken;
            response.availableProfiles = this.availableProfiles;
            response.selectedProfile = this.selectedProfile;
            response.user = this.user;
            return response;
        }
    }
}
