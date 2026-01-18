package me.kmathers.kmauth.controller;

import me.kmathers.kmauth.config.KmAuthProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Authlib-injector metadata endpoints.
 * Required for authlib-injector compatibility.
 */
@RestController
public class AuthlibInjectorController {

    private static final Logger log = LoggerFactory.getLogger(AuthlibInjectorController.class);

    private final KmAuthProperties properties;

    public AuthlibInjectorController(KmAuthProperties properties) {
        this.properties = properties;
    }

    /**
     * Root endpoint - returns server metadata.
     * This is used by authlib-injector to discover server capabilities.
     */
    @GetMapping({"", "/"})
    public ResponseEntity<Map<String, Object>> getServerInfo() {
        Map<String, Object> response = buildMetadata();
        return ResponseEntity.ok(response);
    }

    /**
     * Authlib-injector specific endpoint.
     */
    @GetMapping("/authlib-injector")
    public ResponseEntity<Map<String, Object>> getAuthlibInjectorInfo() {
        Map<String, Object> response = buildMetadata();
        return ResponseEntity.ok(response);
    }

    private Map<String, Object> buildMetadata() {
        Map<String, Object> response = new LinkedHashMap<>();

        // Basic server info
        response.put("meta", buildMeta());
        response.put("skinDomains", new String[]{
                extractDomain(properties.getBaseUrl()),
                "localhost"
        });
        response.put("signaturePublickey", ""); // Optional: RSA public key for texture signing

        return response;
    }

    private Map<String, Object> buildMeta() {
        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("serverName", properties.getServerName());
        meta.put("implementationName", "KmAuth");
        meta.put("implementationVersion", "1.0.0");

        Map<String, String> links = new LinkedHashMap<>();
        links.put("homepage", properties.getBaseUrl());
        links.put("register", properties.getBaseUrl() + "/register");
        meta.put("links", links);

        // Feature flags
        meta.put("feature.non_email_login", true);
        meta.put("feature.legacy_skin_api", true);
        meta.put("feature.no_mojang_namespace", true);
        meta.put("feature.enable_mojang_anti_features", false);
        meta.put("feature.enable_profile_key", false);

        return meta;
    }

    private String extractDomain(String url) {
        try {
            java.net.URI uri = java.net.URI.create(url);
            String host = uri.getHost();
            int port = uri.getPort();
            if (port != -1 && port != 80 && port != 443) {
                return host + ":" + port;
            }
            return host;
        } catch (Exception e) {
            log.warn("Failed to extract domain from URL '{}'", url, e);
            return "localhost";
        }
    }
}
