package me.kmathers.kmauth.model;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "invites")
public class Invite {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String code;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "max_uses")
    private int maxUses = 1;

    @Column(name = "use_count")
    private int useCount = 0;

    public Invite() {
    }

    public Invite(UUID id, String code, User createdBy, Instant createdAt, Instant expiresAt, int maxUses, int useCount) {
        this.id = id;
        this.code = code;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.maxUses = maxUses;
        this.useCount = useCount;
    }

    public boolean isUsable() {
        if (expiresAt != null && Instant.now().isAfter(expiresAt)) {
            return false;
        }
        return useCount < maxUses;
    }

    public void incrementUseCount() {
        this.useCount++;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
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

    public int getMaxUses() {
        return maxUses;
    }

    public void setMaxUses(int maxUses) {
        this.maxUses = maxUses;
    }

    public int getUseCount() {
        return useCount;
    }

    public void setUseCount(int useCount) {
        this.useCount = useCount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Invite invite = (Invite) o;
        return maxUses == invite.maxUses &&
                useCount == invite.useCount &&
                Objects.equals(id, invite.id) &&
                Objects.equals(code, invite.code) &&
                Objects.equals(createdBy, invite.createdBy) &&
                Objects.equals(createdAt, invite.createdAt) &&
                Objects.equals(expiresAt, invite.expiresAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, code, createdBy, createdAt, expiresAt, maxUses, useCount);
    }

    @Override
    public String toString() {
        return "Invite{" +
                "id=" + id +
                ", code='" + code + '\'' +
                ", createdBy=" + createdBy +
                ", createdAt=" + createdAt +
                ", expiresAt=" + expiresAt +
                ", maxUses=" + maxUses +
                ", useCount=" + useCount +
                '}';
    }

    public static InviteBuilder builder() {
        return new InviteBuilder();
    }

    public static class InviteBuilder {
        private UUID id;
        private String code;
        private User createdBy;
        private Instant createdAt = Instant.now();
        private Instant expiresAt;
        private int maxUses = 1;
        private int useCount = 0;

        InviteBuilder() {
        }

        public InviteBuilder id(UUID id) {
            this.id = id;
            return this;
        }

        public InviteBuilder code(String code) {
            this.code = code;
            return this;
        }

        public InviteBuilder createdBy(User createdBy) {
            this.createdBy = createdBy;
            return this;
        }

        public InviteBuilder createdAt(Instant createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public InviteBuilder expiresAt(Instant expiresAt) {
            this.expiresAt = expiresAt;
            return this;
        }

        public InviteBuilder maxUses(int maxUses) {
            this.maxUses = maxUses;
            return this;
        }

        public InviteBuilder useCount(int useCount) {
            this.useCount = useCount;
            return this;
        }

        public Invite build() {
            return new Invite(id, code, createdBy, createdAt, expiresAt, maxUses, useCount);
        }

        @Override
        public String toString() {
            return "Invite.InviteBuilder{" +
                    "id=" + id +
                    ", code='" + code + '\'' +
                    ", createdBy=" + createdBy +
                    ", createdAt=" + createdAt +
                    ", expiresAt=" + expiresAt +
                    ", maxUses=" + maxUses +
                    ", useCount=" + useCount +
                    '}';
        }
    }
}
