package dev.ather.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public class ConfigManager {
    private final ModuleManager moduleManager;
    private final ProfileManager profileManager;
    private final HudManager hudManager;
    private final ThemeManager themeManager;
    private final DiagnosticsManager diagnostics;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public ConfigManager(ModuleManager moduleManager, ProfileManager profileManager,
                         HudManager hudManager, ThemeManager themeManager,
                         DiagnosticsManager diagnostics) {
        this.moduleManager = moduleManager;
        this.profileManager = profileManager;
        this.hudManager = hudManager;
        this.themeManager = themeManager;
        this.diagnostics = diagnostics;
    }

    public void loadAll() {
        moduleManager.loadBundledModules();
        profileManager.loadBundledProfiles();
        diagnostics.info("ConfigManager", "Załadowano " + moduleManager.getAll().size() + " modułów i " + profileManager.getProfiles().size() + " profili.");
    }

    public void saveConfig() {
        try {
            Path dir = FabricLoader.getInstance().getConfigDir().resolve("ather-client");
            Files.createDirectories(dir);
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("activeProfileId", profileManager.getActiveProfileId());
            payload.put("themeId", themeManager.getActiveThemeId());
            payload.put("enabledModules", moduleManager.getAll().stream().filter(m -> m.enabled).map(m -> m.id).toList());
            Files.writeString(dir.resolve("config.json"), gson.toJson(payload));
            diagnostics.info("ConfigManager", "Zapisano config/ather-client/config.json");
        } catch (Exception e) {
            diagnostics.warn("ConfigManager", "Błąd zapisu: " + e.getMessage());
        }
    }
}
