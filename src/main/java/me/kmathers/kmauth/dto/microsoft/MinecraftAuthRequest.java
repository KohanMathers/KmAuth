package me.kmathers.kmauth.dto.microsoft;

import com.fasterxml.jackson.annotation.JsonProperty;

public class MinecraftAuthRequest {

    @JsonProperty("identityToken")
    private String identityToken;

    /* ===================== */
    /* Getters / Setters     */
    /* ===================== */

    public String getIdentityToken() {
        return identityToken;
    }

    public void setIdentityToken(String identityToken) {
        this.identityToken = identityToken;
    }

    /* ===================== */
    /* Builder               */
    /* ===================== */

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {

        private String identityToken;

        public Builder identityToken(String identityToken) {
            this.identityToken = identityToken;
            return this;
        }

        public MinecraftAuthRequest build() {
            MinecraftAuthRequest request = new MinecraftAuthRequest();
            request.identityToken = this.identityToken;
            return request;
        }
    }
}
