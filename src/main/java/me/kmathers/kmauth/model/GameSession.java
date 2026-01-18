package me.kmathers.kmauth.model;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "game_sessions")
public class GameSession {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "server_id", nullable = false)
    private String serverId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id", nullable = false)
    private Player player;

    @Column(name = "client_ip")
    private String clientIp;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(nullable = false)
    private boolean verified = false;

    public GameSession() {
    }

    public GameSession(UUID id, String serverId, Player player, String clientIp,
                       Instant createdAt, Instant expiresAt, boolean verified) {
        this.id = id;
        this.serverId = serverId;
        this.player = player;
        this.clientIp = clientIp;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.verified = verified;
    }

    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt);
    }

    public boolean isUsable() {
        return !verified && !isExpired();
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getServerId() {
        return serverId;
    }

    public void setServerId(String serverId) {
        this.serverId = serverId;
    }

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public String getClientIp() {
        return clientIp;
    }

    public void setClientIp(String clientIp) {
        this.clientIp = clientIp;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public boolean isVerified() {
        return verified;
    }

    public void setVerified(boolean verified) {
        this.verified = verified;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        GameSession that = (GameSession) o;
        return verified == that.verified &&
                Objects.equals(id, that.id) &&
                Objects.equals(serverId, that.serverId) &&
                Objects.equals(player, that.player) &&
                Objects.equals(clientIp, that.clientIp) &&
                Objects.equals(createdAt, that.createdAt) &&
                Objects.equals(expiresAt, that.expiresAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, serverId, player, clientIp, createdAt, expiresAt, verified);
    }

    @Override
    public String toString() {
        return "GameSession{" +
                "id=" + id +
                ", serverId='" + serverId + '\'' +
                ", player=" + player +
                ", clientIp='" + clientIp + '\'' +
                ", createdAt=" + createdAt +
                ", expiresAt=" + expiresAt +
                ", verified=" + verified +
                '}';
    }

    public static GameSessionBuilder builder() {
        return new GameSessionBuilder();
    }

    public static class GameSessionBuilder {
        private UUID id;
        private String serverId;
        private Player player;
        private String clientIp;
        private Instant createdAt = Instant.now();
        private Instant expiresAt;
        private boolean verified = false;

        GameSessionBuilder() {
        }

        public GameSessionBuilder id(UUID id) {
            this.id = id;
            return this;
        }

        public GameSessionBuilder serverId(String serverId) {
            this.serverId = serverId;
            return this;
        }

        public GameSessionBuilder player(Player player) {
            this.player = player;
            return this;
        }

        public GameSessionBuilder clientIp(String clientIp) {
            this.clientIp = clientIp;
            return this;
        }

        public GameSessionBuilder createdAt(Instant createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public GameSessionBuilder expiresAt(Instant expiresAt) {
            this.expiresAt = expiresAt;
            return this;
        }

        public GameSessionBuilder verified(boolean verified) {
            this.verified = verified;
            return this;
        }

        public GameSession build() {
            return new GameSession(id, serverId, player, clientIp, createdAt, expiresAt, verified);
        }

        @Override
        public String toString() {
            return "GameSession.GameSessionBuilder{" +
                    "id=" + id +
                    ", serverId='" + serverId + '\'' +
                    ", player=" + player +
                    ", clientIp='" + clientIp + '\'' +
                    ", createdAt=" + createdAt +
                    ", expiresAt=" + expiresAt +
                    ", verified=" + verified +
                    '}';
        }
    }
}
