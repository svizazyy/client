package dev.ather.core;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.ather.module.AtherModule;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ProfileManager {
    public static class ProfileData {
        public String id;
        public String name;
        public String description;
        public String themeId;
        public String tag;
        public Set<String> enabledIds = new HashSet<>();
    }

    private final ModuleManager moduleManager;
    private final ThemeManager themeManager;
    private final List<ProfileData> profiles = new ArrayList<>();
    private String activeProfileId = "pvp-box";

    public ProfileManager(ModuleManager moduleManager, ThemeManager themeManager) {
        this.moduleManager = moduleManager;
        this.themeManager = themeManager;
    }

    public void loadBundledProfiles() {
        profiles.clear();
        try (InputStream is = ProfileManager.class.getResourceAsStream("/assets/ather/profiles.json")) {
            if (is == null) return;
            JsonObject root = JsonParser.parseReader(new InputStreamReader(is, StandardCharsets.UTF_8)).getAsJsonObject();
            if (root.has("activeProfileId")) {
                activeProfileId = root.get("activeProfileId").getAsString();
            }
            JsonArray arr = root.getAsJsonArray("profiles");
            for (JsonElement el : arr) {
                JsonObject obj = el.getAsJsonObject();
                ProfileData p = new ProfileData();
                p.id = obj.get("id").getAsString();
                p.name = obj.get("name").getAsString();
                p.description = obj.get("description").getAsString();
                p.themeId = obj.get("themeId").getAsString();
                p.tag = obj.has("tag") ? obj.get("tag").getAsString() : "Profil";
                if (obj.has("enabledModuleIds")) {
                    for (JsonElement mid : obj.getAsJsonArray("enabledModuleIds")) {
                        p.enabledIds.add(mid.getAsString());
                    }
                }
                profiles.add(p);
            }
        } catch (Exception ignored) {
        }
    }

    public void applyProfile(String id) {
        for (ProfileData p : profiles) {
            if (p.id.equals(id)) {
                this.activeProfileId = p.id;
                for (AtherModule m : moduleManager.getAll()) {
                    m.enabled = p.enabledIds.contains(m.id);
                }
                themeManager.applyTheme(p.themeId);
                return;
            }
        }
    }

    public List<ProfileData> getProfiles() { return profiles; }
    public String getActiveProfileId() { return activeProfileId; }

    public String getActiveProfileName() {
        for (ProfileData p : profiles) {
            if (p.id.equals(activeProfileId)) return p.name;
        }
        return "Pudełko PvP";
    }
}
