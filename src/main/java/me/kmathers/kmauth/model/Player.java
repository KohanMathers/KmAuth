package me.kmathers.kmauth.model;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "players")
public class Player {

    @Id
    private UUID uuid;

    @Column(nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "skin_url")
    private String skinUrl;

    @Column(name = "skin_variant")
    @Enumerated(EnumType.STRING)
    private SkinVariant skinVariant = SkinVariant.CLASSIC;

    @Column(name = "cape_url")
    private String capeUrl;

    @Column(name = "skin_signature")
    @Lob
    private String skinSignature;

    @Column(name = "cape_signature")
    @Lob
    private String capeSignature;

    @Column(nullable = false)
    private boolean selected = false;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "name_last_changed")
    private Instant nameLastChanged;

    public enum SkinVariant {
        CLASSIC, SLIM
    }

    public Player() {
    }

    public Player(UUID uuid, String name, User user, String skinUrl, SkinVariant skinVariant, String capeUrl,
                  String skinSignature, String capeSignature, boolean selected, Instant createdAt, Instant nameLastChanged) {
        this.uuid = uuid;
        this.name = name;
        this.user = user;
        this.skinUrl = skinUrl;
        this.skinVariant = skinVariant;
        this.capeUrl = capeUrl;
        this.skinSignature = skinSignature;
        this.capeSignature = capeSignature;
        this.selected = selected;
        this.createdAt = createdAt;
        this.nameLastChanged = nameLastChanged;
    }

    public String getUuidNoDashes() {
        return uuid.toString().replace("-", "");
    }

    public UUID getUuid() {
        return uuid;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getSkinUrl() {
        return skinUrl;
    }

    public void setSkinUrl(String skinUrl) {
        this.skinUrl = skinUrl;
    }

    public SkinVariant getSkinVariant() {
        return skinVariant;
    }

    public void setSkinVariant(SkinVariant skinVariant) {
        this.skinVariant = skinVariant;
    }

    public String getCapeUrl() {
        return capeUrl;
    }

    public void setCapeUrl(String capeUrl) {
        this.capeUrl = capeUrl;
    }

    public String getSkinSignature() {
        return skinSignature;
    }

    public void setSkinSignature(String skinSignature) {
        this.skinSignature = skinSignature;
    }

    public String getCapeSignature() {
        return capeSignature;
    }

    public void setCapeSignature(String capeSignature) {
        this.capeSignature = capeSignature;
    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getNameLastChanged() {
        return nameLastChanged;
    }

    public void setNameLastChanged(Instant nameLastChanged) {
        this.nameLastChanged = nameLastChanged;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Player player = (Player) o;
        return selected == player.selected &&
                Objects.equals(uuid, player.uuid) &&
                Objects.equals(name, player.name) &&
                Objects.equals(user, player.user) &&
                Objects.equals(skinUrl, player.skinUrl) &&
                skinVariant == player.skinVariant &&
                Objects.equals(capeUrl, player.capeUrl) &&
                Objects.equals(skinSignature, player.skinSignature) &&
                Objects.equals(capeSignature, player.capeSignature) &&
                Objects.equals(createdAt, player.createdAt) &&
                Objects.equals(nameLastChanged, player.nameLastChanged);
    }

    @Override
    public int hashCode() {
        return Objects.hash(uuid, name, user, skinUrl, skinVariant, capeUrl, skinSignature, capeSignature, selected, createdAt, nameLastChanged);
    }

    @Override
    public String toString() {
        return "Player{" +
                "uuid=" + uuid +
                ", name='" + name + '\'' +
                ", user=" + user +
                ", skinUrl='" + skinUrl + '\'' +
                ", skinVariant=" + skinVariant +
                ", capeUrl='" + capeUrl + '\'' +
                ", skinSignature='" + skinSignature + '\'' +
                ", capeSignature='" + capeSignature + '\'' +
                ", selected=" + selected +
                ", createdAt=" + createdAt +
                ", nameLastChanged=" + nameLastChanged +
                '}';
    }

    public static PlayerBuilder builder() {
        return new PlayerBuilder();
    }

    public static class PlayerBuilder {
        private UUID uuid;
        private String name;
        private User user;
        private String skinUrl;
        private SkinVariant skinVariant = SkinVariant.CLASSIC;
        private String capeUrl;
        private String skinSignature;
        private String capeSignature;
        private boolean selected = false;
        private Instant createdAt = Instant.now();
        private Instant nameLastChanged;

        PlayerBuilder() {
        }

        public PlayerBuilder uuid(UUID uuid) {
            this.uuid = uuid;
            return this;
        }

        public PlayerBuilder name(String name) {
            this.name = name;
            return this;
        }

        public PlayerBuilder user(User user) {
            this.user = user;
            return this;
        }

        public PlayerBuilder skinUrl(String skinUrl) {
            this.skinUrl = skinUrl;
            return this;
        }

        public PlayerBuilder skinVariant(SkinVariant skinVariant) {
            this.skinVariant = skinVariant;
            return this;
        }

        public PlayerBuilder capeUrl(String capeUrl) {
            this.capeUrl = capeUrl;
            return this;
        }

        public PlayerBuilder skinSignature(String skinSignature) {
            this.skinSignature = skinSignature;
            return this;
        }

        public PlayerBuilder capeSignature(String capeSignature) {
            this.capeSignature = capeSignature;
            return this;
        }

        public PlayerBuilder selected(boolean selected) {
            this.selected = selected;
            return this;
        }

        public PlayerBuilder createdAt(Instant createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public PlayerBuilder nameLastChanged(Instant nameLastChanged) {
            this.nameLastChanged = nameLastChanged;
            return this;
        }

        public Player build() {
            return new Player(uuid, name, user, skinUrl, skinVariant, capeUrl, skinSignature, capeSignature, selected, createdAt, nameLastChanged);
        }

        @Override
        public String toString() {
            return "Player.PlayerBuilder{" +
                    "uuid=" + uuid +
                    ", name='" + name + '\'' +
                    ", user=" + user +
                    ", skinUrl='" + skinUrl + '\'' +
                    ", skinVariant=" + skinVariant +
                    ", capeUrl='" + capeUrl + '\'' +
                    ", skinSignature='" + skinSignature + '\'' +
                    ", capeSignature='" + capeSignature + '\'' +
                    ", selected=" + selected +
                    ", createdAt=" + createdAt +
                    ", nameLastChanged=" + nameLastChanged +
                    '}';
        }
    }
}
