package me.kmathers.kmauth.dto.microsoft;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

public class XboxAuthResponse {

    @JsonProperty("IssueInstant")
    private String issueInstant;

    @JsonProperty("NotAfter")
    private String notAfter;

    @JsonProperty("Token")
    private String token;

    @JsonProperty("DisplayClaims")
    private DisplayClaims displayClaims;

    /* ===================== */
    /* Getters / Setters     */
    /* ===================== */

    public String getIssueInstant() {
        return issueInstant;
    }

    public void setIssueInstant(String issueInstant) {
        this.issueInstant = issueInstant;
    }

    public String getNotAfter() {
        return notAfter;
    }

    public void setNotAfter(String notAfter) {
        this.notAfter = notAfter;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public DisplayClaims getDisplayClaims() {
        return displayClaims;
    }

    public void setDisplayClaims(DisplayClaims displayClaims) {
        this.displayClaims = displayClaims;
    }

    /* ===================== */
    /* Helper                */
    /* ===================== */

    public String getUserHash() {
        if (displayClaims != null
                && displayClaims.getXui() != null
                && !displayClaims.getXui().isEmpty()) {
            return displayClaims.getXui().get(0).get("uhs");
        }
        return null;
    }

    /* ===================== */
    /* Nested DTO            */
    /* ===================== */

    public static class DisplayClaims {

        private List<Map<String, String>> xui;

        public List<Map<String, String>> getXui() {
            return xui;
        }

        public void setXui(List<Map<String, String>> xui) {
            this.xui = xui;
        }
    }
}
