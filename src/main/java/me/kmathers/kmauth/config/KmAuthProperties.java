package me.kmathers.kmauth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "kmauth")
public class KmAuthProperties {

    private String serverName = "KmAuth";
    private String baseUrl = "http://localhost:8080";

    private boolean requireInvite = false;
    private boolean allowMicrosoftAuth = true;
    private boolean allowPasswordAuth = true;

    private int tokenValidityHours = 720; // 30 days
    private int sessionValiditySeconds = 30;

    private String defaultSkinUrl;
    private String defaultCapeUrl;

    private Signing signing = new Signing();
    private Microsoft microsoft = new Microsoft();
    private RateLimit rateLimit = new RateLimit();

    /* ===================== */
    /* Getters and Setters   */
    /* ===================== */

    public String getServerName() {
        return serverName;
    }

    public void setServerName(String serverName) {
        this.serverName = serverName;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public boolean isRequireInvite() {
        return requireInvite;
    }

    public void setRequireInvite(boolean requireInvite) {
        this.requireInvite = requireInvite;
    }

    public boolean isAllowMicrosoftAuth() {
        return allowMicrosoftAuth;
    }

    public void setAllowMicrosoftAuth(boolean allowMicrosoftAuth) {
        this.allowMicrosoftAuth = allowMicrosoftAuth;
    }

    public boolean isAllowPasswordAuth() {
        return allowPasswordAuth;
    }

    public void setAllowPasswordAuth(boolean allowPasswordAuth) {
        this.allowPasswordAuth = allowPasswordAuth;
    }

    public int getTokenValidityHours() {
        return tokenValidityHours;
    }

    public void setTokenValidityHours(int tokenValidityHours) {
        this.tokenValidityHours = tokenValidityHours;
    }

    public int getSessionValiditySeconds() {
        return sessionValiditySeconds;
    }

    public void setSessionValiditySeconds(int sessionValiditySeconds) {
        this.sessionValiditySeconds = sessionValiditySeconds;
    }

    public String getDefaultSkinUrl() {
        return defaultSkinUrl;
    }

    public void setDefaultSkinUrl(String defaultSkinUrl) {
        this.defaultSkinUrl = defaultSkinUrl;
    }

    public String getDefaultCapeUrl() {
        return defaultCapeUrl;
    }

    public void setDefaultCapeUrl(String defaultCapeUrl) {
        this.defaultCapeUrl = defaultCapeUrl;
    }

    public Signing getSigning() {
        return signing;
    }

    public void setSigning(Signing signing) {
        this.signing = signing;
    }

    public Microsoft getMicrosoft() {
        return microsoft;
    }

    public void setMicrosoft(Microsoft microsoft) {
        this.microsoft = microsoft;
    }

    public RateLimit getRateLimit() {
        return rateLimit;
    }

    public void setRateLimit(RateLimit rateLimit) {
        this.rateLimit = rateLimit;
    }

    /* ===================== */
    /* Nested Classes        */
    /* ===================== */

    public static class Signing {

        private String privateKeyPath;
        private String publicKeyPath;

        public String getPrivateKeyPath() {
            return privateKeyPath;
        }

        public void setPrivateKeyPath(String privateKeyPath) {
            this.privateKeyPath = privateKeyPath;
        }

        public String getPublicKeyPath() {
            return publicKeyPath;
        }

        public void setPublicKeyPath(String publicKeyPath) {
            this.publicKeyPath = publicKeyPath;
        }
    }

    public static class Microsoft {

        private String clientId;
        private String clientSecret;
        private String redirectUri = "http://localhost:8080/auth/microsoft/callback";

        public String getClientId() {
            return clientId;
        }

        public void setClientId(String clientId) {
            this.clientId = clientId;
        }

        public String getClientSecret() {
            return clientSecret;
        }

        public void setClientSecret(String clientSecret) {
            this.clientSecret = clientSecret;
        }

        public String getRedirectUri() {
            return redirectUri;
        }

        public void setRedirectUri(String redirectUri) {
            this.redirectUri = redirectUri;
        }
    }

    public static class RateLimit {

        private int authRequestsPerMinute = 10;
        private int sessionRequestsPerMinute = 60;

        public int getAuthRequestsPerMinute() {
            return authRequestsPerMinute;
        }

        public void setAuthRequestsPerMinute(int authRequestsPerMinute) {
            this.authRequestsPerMinute = authRequestsPerMinute;
        }

        public int getSessionRequestsPerMinute() {
            return sessionRequestsPerMinute;
        }

        public void setSessionRequestsPerMinute(int sessionRequestsPerMinute) {
            this.sessionRequestsPerMinute = sessionRequestsPerMinute;
        }
    }
}
