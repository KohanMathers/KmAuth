package me.kmathers.kmauth.dto.microsoft;

import java.util.List;

public class MinecraftProfileResponse {

    private String id;
    private String name;

    private List<Skin> skins;
    private List<Cape> capes;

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

    public List<Skin> getSkins() {
        return skins;
    }

    public void setSkins(List<Skin> skins) {
        this.skins = skins;
    }

    public List<Cape> getCapes() {
        return capes;
    }

    public void setCapes(List<Cape> capes) {
        this.capes = capes;
    }

    /* ===================== */
    /* Helper methods        */
    /* ===================== */

    public Skin getActiveSkin() {
        if (skins == null) return null;
        return skins.stream()
                .filter(s -> "ACTIVE".equals(s.getState()))
                .findFirst()
                .orElse(null);
    }

    public Cape getActiveCape() {
        if (capes == null) return null;
        return capes.stream()
                .filter(c -> "ACTIVE".equals(c.getState()))
                .findFirst()
                .orElse(null);
    }

    /* ===================== */
    /* Nested DTOs           */
    /* ===================== */

    public static class Skin {

        private String id;
        private String state;
        private String url;
        private String variant;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getState() {
            return state;
        }

        public void setState(String state) {
            this.state = state;
        }

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public String getVariant() {
            return variant;
        }

        public void setVariant(String variant) {
            this.variant = variant;
        }
    }

    public static class Cape {

        private String id;
        private String state;
        private String url;
        private String alias;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getState() {
            return state;
        }

        public void setState(String state) {
            this.state = state;
        }

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public String getAlias() {
            return alias;
        }

        public void setAlias(String alias) {
            this.alias = alias;
        }
    }
}
