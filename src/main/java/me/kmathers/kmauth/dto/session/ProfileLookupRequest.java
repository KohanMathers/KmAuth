package me.kmathers.kmauth.dto.session;

import java.util.List;

public class ProfileLookupRequest {

    private List<String> names;

    /* ===================== */
    /* Getters / Setters     */
    /* ===================== */

    public List<String> getNames() {
        return names;
    }

    public void setNames(List<String> names) {
        this.names = names;
    }
}
