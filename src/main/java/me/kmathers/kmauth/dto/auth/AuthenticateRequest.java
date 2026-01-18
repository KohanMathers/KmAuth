package me.kmathers.kmauth.dto.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public class AuthenticateRequest {

    @NotBlank
    private String username;

    @NotBlank
    private String password;

    @JsonProperty("clientToken")
    private String clientToken;

    @JsonProperty("requestUser")
    private boolean requestUser = false;

    private Agent agent;

    /* ===================== */
    /* Getters / Setters     */
    /* ===================== */

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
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

    public Agent getAgent() {
        return agent;
    }

    public void setAgent(Agent agent) {
        this.agent = agent;
    }

    /* ===================== */
    /* Inner DTO             */
    /* ===================== */

    public static class Agent {

        private String name = "Minecraft";
        private int version = 1;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getVersion() {
            return version;
        }

        public void setVersion(int version) {
            this.version = version;
        }
    }
}
