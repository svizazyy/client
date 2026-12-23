package dev.ather.module;

public class ModuleSetting {
    public String key;
    public Object value;

    public ModuleSetting(String key, Object value) {
        this.key = key;
        this.value = value;
    }

    public boolean asBoolean(boolean fallback) {
        return value instanceof Boolean b ? b : fallback;
    }

    public double asDouble(double fallback) {
        return value instanceof Number n ? n.doubleValue() : fallback;
    }

    public String asString(String fallback) {
        return value != null ? String.valueOf(value) : fallback;
    }
}
