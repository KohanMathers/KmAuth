package me.kmathers.kmauth.dto.profile;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class TexturesProperty {

    private long timestamp;

    @JsonProperty("profileId")
    private String profileId;

    @JsonProperty("profileName")
    private String profileName;

    private Map<String, TextureData> textures;

    /* ===================== */
    /* Getters / Setters     */
    /* ===================== */

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String getProfileId() {
        return profileId;
    }

    public void setProfileId(String profileId) {
        this.profileId = profileId;
    }

    public String getProfileName() {
        return profileName;
    }

    public void setProfileName(String profileName) {
        this.profileName = profileName;
    }

    public Map<String, TextureData> getTextures() {
        return textures;
    }

    public void setTextures(Map<String, TextureData> textures) {
        this.textures = textures;
    }

    /* ===================== */
    /* Builder               */
    /* ===================== */

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {

        private long timestamp;
        private String profileId;
        private String profileName;
        private Map<String, TextureData> textures;

        public Builder timestamp(long timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public Builder profileId(String profileId) {
            this.profileId = profileId;
            return this;
        }

        public Builder profileName(String profileName) {
            this.profileName = profileName;
            return this;
        }

        public Builder textures(Map<String, TextureData> textures) {
            this.textures = textures;
            return this;
        }

        public TexturesProperty build() {
            TexturesProperty prop = new TexturesProperty();
            prop.timestamp = this.timestamp;
            prop.profileId = this.profileId;
            prop.profileName = this.profileName;
            prop.textures = this.textures;
            return prop;
        }
    }

    /* ===================== */
    /* Nested DTO            */
    /* ===================== */

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class TextureData {

        private String url;
        private Map<String, String> metadata;

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public Map<String, String> getMetadata() {
            return metadata;
        }

        public void setMetadata(Map<String, String> metadata) {
            this.metadata = metadata;
        }

        public static Builder builder() {
            return new Builder();
        }

        public static class Builder {

            private String url;
            private Map<String, String> metadata;

            public Builder url(String url) {
                this.url = url;
                return this;
            }

            public Builder metadata(Map<String, String> metadata) {
                this.metadata = metadata;
                return this;
            }

            public TextureData build() {
                TextureData data = new TextureData();
                data.url = this.url;
                data.metadata = this.metadata;
                return data;
            }
        }
    }
}
