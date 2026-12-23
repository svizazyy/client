package dev.ather.module;

public enum ModuleCategory {
    COMBAT("combat", "Walka"),
    MOVEMENT("movement", "Ruch"),
    VISUALS("visuals", "Wizualizacje"),
    PLAYER("player", "Gracz"),
    WORLD("world", "Świat"),
    UTILITY("utility", "Narzędzia"),
    HUD("hud", "Edytor HUD");

    public final String id;
    public final String label;

    ModuleCategory(String id, String label) {
        this.id = id;
        this.label = label;
    }

    public static ModuleCategory fromId(String id) {
        for (ModuleCategory c : values()) {
            if (c.id.equalsIgnoreCase(id)) return c;
        }
        return UTILITY;
    }
}
