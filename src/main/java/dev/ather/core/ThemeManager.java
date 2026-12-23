package dev.ather.core;

public class ThemeManager {
    private String activeThemeId;

    public int background = 0xEE08080F;
    public int sidebar = 0xF50B0B15;
    public int surface = 0xF011111D;
    public int surfaceHover = 0xF2171728;
    public int border = 0x18FFFFFF;
    public int accent = 0xFF8B5CF6;
    public int accentStrong = 0xFF7C3AED;
    public int accentSecondary = 0xFF38BDF8;
    public int textPrimary = 0xFFF3F4FA;
    public int textMuted = 0xFF8B92A9;

    public ThemeManager(String initialId) {
        applyTheme(initialId);
    }

    public void applyTheme(String id) {
        this.activeThemeId = id;
        switch (id) {
            case "cosmic-purple" -> {
                accent = 0xFFA855F7; accentStrong = 0xFF9333EA; accentSecondary = 0xFFF472B6;
            }
            case "neon-blue" -> {
                accent = 0xFF3B82F6; accentStrong = 0xFF2563EB; accentSecondary = 0xFF38BDF8;
            }
            case "cyan" -> {
                accent = 0xFF06B6D4; accentStrong = 0xFF0891B2; accentSecondary = 0xFF22D3EE;
            }
            case "deep-black" -> {
                accent = 0xFF94A3B8; accentStrong = 0xFF475569; accentSecondary = 0xFFE2E8F0;
            }
            case "rainbow" -> {
                accent = 0xFFD946EF; accentStrong = 0xFFC026D3; accentSecondary = 0xFF22D3EE;
            }
            default -> {
                accent = 0xFF8B5CF6; accentStrong = 0xFF7C3AED; accentSecondary = 0xFF38BDF8;
            }
        }
    }

    public String getActiveThemeId() { return activeThemeId; }

    public String getActiveThemeLabel() {
        return switch (activeThemeId) {
            case "cosmic-purple" -> "Kosmiczna Fioletowa";
            case "neon-blue" -> "Neonowy Niebieski";
            case "cyan" -> "Cyjan";
            case "deep-black" -> "Głęboka Czerń";
            case "rainbow" -> "Tęczowy Gradient";
            default -> "Galaxy Violet";
        };
    }
}
