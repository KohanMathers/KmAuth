package me.kmathers.kmauth.dto.auth;

import jakarta.validation.constraints.NotBlank;

public class SignoutRequest {

    @NotBlank
    private String username;

    @NotBlank
    private String password;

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
}
