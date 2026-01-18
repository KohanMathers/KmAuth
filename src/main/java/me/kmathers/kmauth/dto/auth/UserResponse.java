package me.kmathers.kmauth.dto.auth;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserResponse {

    private String id;
    private String username;
    private List<PropertyResponse> properties;

    /* ===================== */
    /* Getters / Setters     */
    /* ===================== */

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public List<PropertyResponse> getProperties() {
        return properties;
    }

    public void setProperties(List<PropertyResponse> properties) {
        this.properties = properties;
    }

    /* ===================== */
    /* Builder               */
    /* ===================== */

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {

        private String id;
        private String username;
        private List<PropertyResponse> properties;

        public Builder id(String id) {
            this.id = id;
            return this;
        }

        public Builder username(String username) {
            this.username = username;
            return this;
        }

        public Builder properties(List<PropertyResponse> properties) {
            this.properties = properties;
            return this;
        }

        public UserResponse build() {
            UserResponse response = new UserResponse();
            response.id = this.id;
            response.username = this.username;
            response.properties = this.properties;
            return response;
        }
    }

    /* ===================== */
    /* Nested DTO            */
    /* ===================== */

    public static class PropertyResponse {

        private String name;
        private String value;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }

        public static Builder builder() {
            return new Builder();
        }

        public static class Builder {

            private String name;
            private String value;

            public Builder name(String name) {
                this.name = name;
                return this;
            }

            public Builder value(String value) {
                this.value = value;
                return this;
            }

            public PropertyResponse build() {
                PropertyResponse prop = new PropertyResponse();
                prop.name = this.name;
                prop.value = this.value;
                return prop;
            }
        }
    }
}
