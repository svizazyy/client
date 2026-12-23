package dev.ather.core;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.ather.module.AtherModule;
import dev.ather.module.ModuleCategory;
import dev.ather.module.ModuleSetting;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ModuleManager {
    private final Map<String, AtherModule> modules = new LinkedHashMap<>();

    public void loadBundledModules() {
        modules.clear();
        try (InputStream is = ModuleManager.class.getResourceAsStream("/assets/ather/modules.json")) {
            if (is == null) return;
            JsonObject root = JsonParser.parseReader(new InputStreamReader(is, StandardCharsets.UTF_8)).getAsJsonObject();
            JsonArray arr = root.getAsJsonArray("modules");
            for (JsonElement el : arr) {
                JsonObject obj = el.getAsJsonObject();
                String keybind = obj.has("keybind") && !obj.get("keybind").isJsonNull()
                        ? obj.get("keybind").getAsString() : null;
                AtherModule m = new AtherModule(
                        obj.get("id").getAsString(),
                        obj.get("name").getAsString(),
                        obj.get("description").getAsString(),
                        ModuleCategory.fromId(obj.get("category").getAsString()),
                        obj.get("subcategory").getAsString(),
                        obj.get("tier").getAsString(),
                        obj.get("enabled").getAsBoolean(),
                        keybind
                );
                if (obj.has("favorite")) {
                    m.favorite = obj.get("favorite").getAsBoolean();
                }
                if (obj.has("settings") && obj.get("settings").isJsonObject()) {
                    for (Map.Entry<String, JsonElement> s : obj.getAsJsonObject("settings").entrySet()) {
                        JsonElement val = s.getValue();
                        if (val.isJsonPrimitive()) {
                            var p = val.getAsJsonPrimitive();
                            Object parsed = p.isBoolean() ? p.getAsBoolean() : p.isNumber() ? p.getAsDouble() : p.getAsString();
                            m.settings.put(s.getKey(), new ModuleSetting(s.getKey(), parsed));
                        }
                    }
                }
                modules.put(m.id, m);
            }
        } catch (Exception ignored) {
        }
    }

    public List<AtherModule> getAll() {
        return new ArrayList<>(modules.values());
    }

    public List<AtherModule> getByCategory(ModuleCategory category) {
        List<AtherModule> list = new ArrayList<>();
        for (AtherModule m : modules.values()) {
            if (m.category == category) list.add(m);
        }
        return list;
    }

    public AtherModule getById(String id) {
        return modules.get(id);
    }

    public boolean isEnabled(String id) {
        AtherModule m = modules.get(id);
        return m != null && m.enabled;
    }

    public int countEnabled() {
        int c = 0;
        for (AtherModule m : modules.values()) if (m.enabled) c++;
        return c;
    }

    public int countEnabledIn(ModuleCategory cat) {
        int c = 0;
        for (AtherModule m : modules.values()) if (m.category == cat && m.enabled) c++;
        return c;
    }

    public int countTotalIn(ModuleCategory cat) {
        int c = 0;
        for (AtherModule m : modules.values()) if (m.category == cat) c++;
        return c;
    }
}
