package me.kmathers.kmauth.model;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String passwordHash;

    @Column(unique = true)
    private String email;

    @Column(name = "microsoft_id", unique = true)
    private String microsoftId;

    @Column(name = "xbox_gamertag")
    private String xboxGamertag;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Player> players = new ArrayList<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Token> tokens = new ArrayList<>();

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "last_login")
    private Instant lastLogin;

    @Column(nullable = false)
    private boolean enabled = true;

    public User() {
    }

    public User(UUID id, String username, String passwordHash, String email, String microsoftId, String xboxGamertag,
                List<Player> players, List<Token> tokens, Instant createdAt, Instant lastLogin, boolean enabled) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.email = email;
        this.microsoftId = microsoftId;
        this.xboxGamertag = xboxGamertag;
        this.players = players;
        this.tokens = tokens;
        this.createdAt = createdAt;
        this.lastLogin = lastLogin;
        this.enabled = enabled;
    }

    public Player getSelectedPlayer() {
        return players.stream()
                .filter(Player::isSelected)
                .findFirst()
                .orElse(players.isEmpty() ? null : players.get(0));
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMicrosoftId() {
        return microsoftId;
    }

    public void setMicrosoftId(String microsoftId) {
        this.microsoftId = microsoftId;
    }

    public String getXboxGamertag() {
        return xboxGamertag;
    }

    public void setXboxGamertag(String xboxGamertag) {
        this.xboxGamertag = xboxGamertag;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public void setPlayers(List<Player> players) {
        this.players = players;
    }

    public List<Token> getTokens() {
        return tokens;
    }

    public void setTokens(List<Token> tokens) {
        this.tokens = tokens;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getLastLogin() {
        return lastLogin;
    }

    public void setLastLogin(Instant lastLogin) {
        this.lastLogin = lastLogin;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return enabled == user.enabled &&
                Objects.equals(id, user.id) &&
                Objects.equals(username, user.username) &&
                Objects.equals(passwordHash, user.passwordHash) &&
                Objects.equals(email, user.email) &&
                Objects.equals(microsoftId, user.microsoftId) &&
                Objects.equals(xboxGamertag, user.xboxGamertag) &&
                Objects.equals(players, user.players) &&
                Objects.equals(tokens, user.tokens) &&
                Objects.equals(createdAt, user.createdAt) &&
                Objects.equals(lastLogin, user.lastLogin);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, username, passwordHash, email, microsoftId, xboxGamertag, players, tokens, createdAt, lastLogin, enabled);
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", passwordHash='" + passwordHash + '\'' +
                ", email='" + email + '\'' +
                ", microsoftId='" + microsoftId + '\'' +
                ", xboxGamertag='" + xboxGamertag + '\'' +
                ", players=" + players +
                ", tokens=" + tokens +
                ", createdAt=" + createdAt +
                ", lastLogin=" + lastLogin +
                ", enabled=" + enabled +
                '}';
    }

    public static UserBuilder builder() {
        return new UserBuilder();
    }

    public static class UserBuilder {
        private UUID id;
        private String username;
        private String passwordHash;
        private String email;
        private String microsoftId;
        private String xboxGamertag;
        private List<Player> players = new ArrayList<>();
        private List<Token> tokens = new ArrayList<>();
        private Instant createdAt = Instant.now();
        private Instant lastLogin;
        private boolean enabled = true;

        UserBuilder() {
        }

        public UserBuilder id(UUID id) {
            this.id = id;
            return this;
        }

        public UserBuilder username(String username) {
            this.username = username;
            return this;
        }

        public UserBuilder passwordHash(String passwordHash) {
            this.passwordHash = passwordHash;
            return this;
        }

        public UserBuilder email(String email) {
            this.email = email;
            return this;
        }

        public UserBuilder microsoftId(String microsoftId) {
            this.microsoftId = microsoftId;
            return this;
        }

        public UserBuilder xboxGamertag(String xboxGamertag) {
            this.xboxGamertag = xboxGamertag;
            return this;
        }

        public UserBuilder players(List<Player> players) {
            this.players = players;
            return this;
        }

        public UserBuilder tokens(List<Token> tokens) {
            this.tokens = tokens;
            return this;
        }

        public UserBuilder createdAt(Instant createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public UserBuilder lastLogin(Instant lastLogin) {
            this.lastLogin = lastLogin;
            return this;
        }

        public UserBuilder enabled(boolean enabled) {
            this.enabled = enabled;
            return this;
        }

        public User build() {
            return new User(id, username, passwordHash, email, microsoftId, xboxGamertag, players, tokens, createdAt, lastLogin, enabled);
        }

        @Override
        public String toString() {
            return "User.UserBuilder{" +
                    "id=" + id +
                    ", username='" + username + '\'' +
                    ", passwordHash='" + passwordHash + '\'' +
                    ", email='" + email + '\'' +
                    ", microsoftId='" + microsoftId + '\'' +
                    ", xboxGamertag='" + xboxGamertag + '\'' +
                    ", players=" + players +
                    ", tokens=" + tokens +
                    ", createdAt=" + createdAt +
                    ", lastLogin=" + lastLogin +
                    ", enabled=" + enabled +
                    '}';
        }
    }
}
