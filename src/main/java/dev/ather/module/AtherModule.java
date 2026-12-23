package dev.ather.module;

import java.util.LinkedHashMap;
import java.util.Map;

public class AtherModule {
    public final String id;
    public final String name;
    public final String description;
    public final ModuleCategory category;
    public final String subcategory;
    public final String tier;
    public boolean enabled;
    public boolean favorite;
    public String keybind;
    public final Map<String, ModuleSetting> settings = new LinkedHashMap<>();

    public AtherModule(String id, String name, String description, ModuleCategory category,
                       String subcategory, String tier, boolean enabled, String keybind) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.subcategory = subcategory;
        this.tier = tier;
        this.enabled = enabled;
        this.keybind = keybind;
    }

    public void toggle() {
        this.enabled = !this.enabled;
    }
}
