package me.kmathers.kmauth.dto.session;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class HasJoinedResponse {

    private String id;
    private String name;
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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
        private String name;
        private List<PropertyResponse> properties;

        public Builder id(String id) {
            this.id = id;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder properties(List<PropertyResponse> properties) {
            this.properties = properties;
            return this;
        }

        public HasJoinedResponse build() {
            HasJoinedResponse response = new HasJoinedResponse();
            response.id = this.id;
            response.name = this.name;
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
        private String signature;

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

        public String getSignature() {
            return signature;
        }

        public void setSignature(String signature) {
            this.signature = signature;
        }

        public static Builder builder() {
            return new Builder();
        }

        public static class Builder {

            private String name;
            private String value;
            private String signature;

            public Builder name(String name) {
                this.name = name;
                return this;
            }

            public Builder value(String value) {
                this.value = value;
                return this;
            }

            public Builder signature(String signature) {
                this.signature = signature;
                return this;
            }

            public PropertyResponse build() {
                PropertyResponse prop = new PropertyResponse();
                prop.name = this.name;
                prop.value = this.value;
                prop.signature = this.signature;
                return prop;
            }
        }
    }
}
