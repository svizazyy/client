package dev.ather.core;

import dev.ather.module.AtherModule;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;
import java.util.HashMap;
import java.util.Map;

public class KeybindManager {
    private final ModuleManager moduleManager;
    private final DiagnosticsManager diagnostics;
    private final Map<Integer, Boolean> prevPressed = new HashMap<>();

    public KeybindManager(ModuleManager moduleManager, DiagnosticsManager diagnostics) {
        this.moduleManager = moduleManager;
        this.diagnostics = diagnostics;
    }

    public void onTick(MinecraftClient mc) {
        if (mc.currentScreen != null) return;
        long handle = mc.getWindow().getHandle();
        for (AtherModule m : moduleManager.getAll()) {
            if (m.keybind == null || m.keybind.length() != 1) continue;
            int code = Character.toUpperCase(m.keybind.charAt(0));
            boolean down = GLFW.glfwGetKey(handle, code) == GLFW.GLFW_PRESS;
            boolean was = prevPressed.getOrDefault(code, false);
            if (down && !was) {
                m.toggle();
                diagnostics.info("Keybind", m.name + " -> " + (m.enabled ? "ON" : "OFF"));
            }
            prevPressed.put(code, down);
        }
    }
}
