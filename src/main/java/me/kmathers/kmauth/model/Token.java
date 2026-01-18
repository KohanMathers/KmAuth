package me.kmathers.kmauth.model;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "tokens")
public class Token {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "access_token", nullable = false, unique = true)
    private String accessToken;

    @Column(name = "client_token", nullable = false)
    private String clientToken;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id")
    private Player player;

    @Column(name = "issued_at", nullable = false)
    private Instant issuedAt = Instant.now();

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(nullable = false)
    private boolean valid = true;

    public Token() {
    }

    public Token(UUID id, String accessToken, String clientToken, User user, Player player,
                 Instant issuedAt, Instant expiresAt, boolean valid) {
        this.id = id;
        this.accessToken = accessToken;
        this.clientToken = clientToken;
        this.user = user;
        this.player = player;
        this.issuedAt = issuedAt;
        this.expiresAt = expiresAt;
        this.valid = valid;
    }

    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt);
    }

    public boolean isUsable() {
        return valid && !isExpired();
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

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

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public Instant getIssuedAt() {
        return issuedAt;
    }

    public void setIssuedAt(Instant issuedAt) {
        this.issuedAt = issuedAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Token token = (Token) o;
        return valid == token.valid &&
                Objects.equals(id, token.id) &&
                Objects.equals(accessToken, token.accessToken) &&
                Objects.equals(clientToken, token.clientToken) &&
                Objects.equals(user, token.user) &&
                Objects.equals(player, token.player) &&
                Objects.equals(issuedAt, token.issuedAt) &&
                Objects.equals(expiresAt, token.expiresAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, accessToken, clientToken, user, player, issuedAt, expiresAt, valid);
    }

    @Override
    public String toString() {
        return "Token{" +
                "id=" + id +
                ", accessToken='" + accessToken + '\'' +
                ", clientToken='" + clientToken + '\'' +
                ", user=" + user +
                ", player=" + player +
                ", issuedAt=" + issuedAt +
                ", expiresAt=" + expiresAt +
                ", valid=" + valid +
                '}';
    }

    public static TokenBuilder builder() {
        return new TokenBuilder();
    }

    public static class TokenBuilder {
        private UUID id;
        private String accessToken;
        private String clientToken;
        private User user;
        private Player player;
        private Instant issuedAt = Instant.now();
        private Instant expiresAt;
        private boolean valid = true;

        TokenBuilder() {
        }

        public TokenBuilder id(UUID id) {
            this.id = id;
            return this;
        }

        public TokenBuilder accessToken(String accessToken) {
            this.accessToken = accessToken;
            return this;
        }

        public TokenBuilder clientToken(String clientToken) {
            this.clientToken = clientToken;
            return this;
        }

        public TokenBuilder user(User user) {
            this.user = user;
            return this;
        }

        public TokenBuilder player(Player player) {
            this.player = player;
            return this;
        }

        public TokenBuilder issuedAt(Instant issuedAt) {
            this.issuedAt = issuedAt;
            return this;
        }

        public TokenBuilder expiresAt(Instant expiresAt) {
            this.expiresAt = expiresAt;
            return this;
        }

        public TokenBuilder valid(boolean valid) {
            this.valid = valid;
            return this;
        }

        public Token build() {
            return new Token(id, accessToken, clientToken, user, player, issuedAt, expiresAt, valid);
        }

        @Override
        public String toString() {
            return "Token.TokenBuilder{" +
                    "id=" + id +
                    ", accessToken='" + accessToken + '\'' +
                    ", clientToken='" + clientToken + '\'' +
                    ", user=" + user +
                    ", player=" + player +
                    ", issuedAt=" + issuedAt +
                    ", expiresAt=" + expiresAt +
                    ", valid=" + valid +
                    '}';
        }
    }
}
