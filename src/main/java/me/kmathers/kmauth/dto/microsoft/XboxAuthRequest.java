package me.kmathers.kmauth.dto.microsoft;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

public class XboxAuthRequest {

    @JsonProperty("Properties")
    private Map<String, Object> properties;

    @JsonProperty("RelyingParty")
    private String relyingParty;

    @JsonProperty("TokenType")
    private String tokenType;

    /* ===================== */
    /* Getters / Setters     */
    /* ===================== */

    public Map<String, Object> getProperties() {
        return properties;
    }

    public void setProperties(Map<String, Object> properties) {
        this.properties = properties;
    }

    public String getRelyingParty() {
        return relyingParty;
    }

    public void setRelyingParty(String relyingParty) {
        this.relyingParty = relyingParty;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    /* ===================== */
    /* Builder               */
    /* ===================== */

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {

        private Map<String, Object> properties;
        private String relyingParty;
        private String tokenType;

        public Builder properties(Map<String, Object> properties) {
            this.properties = properties;
            return this;
        }

        public Builder relyingParty(String relyingParty) {
            this.relyingParty = relyingParty;
            return this;
        }

        public Builder tokenType(String tokenType) {
            this.tokenType = tokenType;
            return this;
        }

        public XboxAuthRequest build() {
            XboxAuthRequest request = new XboxAuthRequest();
            request.properties = this.properties;
            request.relyingParty = this.relyingParty;
            request.tokenType = this.tokenType;
            return request;
        }
    }
}
